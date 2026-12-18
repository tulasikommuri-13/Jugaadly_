package com.jugaadly.market.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.jugaadly.market.dto.ExchangeResponse;
import com.jugaadly.market.dto.ResolutionRequest;
import com.jugaadly.market.dto.Stock;
import com.jugaadly.market.entity.DisputeResolution;
import com.jugaadly.market.entity.Exchange;
import com.jugaadly.market.entity.ExchangeRequest;
import com.jugaadly.market.entity.HandoverConfirmation;
import com.jugaadly.market.entity.InventoryMovement;
import com.jugaadly.market.entity.MaterialListing;
import com.jugaadly.market.enums.ExchangeStatus;
import com.jugaadly.market.enums.ListingStatus;
import com.jugaadly.market.enums.MovementType;
import com.jugaadly.market.enums.ParticipantRole;
import com.jugaadly.market.enums.RequestStatus;
import com.jugaadly.market.event.RealtimeEvent;
import com.jugaadly.market.mapper.ExchangeMapper;
import com.jugaadly.market.repository.DisputeResolutionRepository;
import com.jugaadly.market.repository.ExchangeRepository;
import com.jugaadly.market.repository.ExchangeRequestRepository;
import com.jugaadly.market.repository.InventoryMovementRepository;
import com.jugaadly.market.repository.MaterialListingRepository;
import com.jugaadly.market.repository.HandoverConfirmationRepository;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DisputeService {

    private final DisputeResolutionRepository resolutions;
    private final ExchangeRepository exchanges;
    private final ExchangeRequestRepository requests;
    private final MaterialListingRepository listings;
    private final HandoverConfirmationRepository confirmations;
    private final InventoryMovementRepository movements;
    private final InventoryService inventory;
    private final ExchangeMapper mapper;
    private final NotificationService notifications;
    private final ApplicationEventPublisher events;
    private final EntityManager entityManager;

    @Transactional(readOnly = true)
    public List<ExchangeResponse> getDisputes() {

        return entityManager.createQuery(
                """
                select e from Exchange e
                where e.status in :statuses
                order by e.createdAt desc
                """,
                Exchange.class)
                .setParameter("statuses", List.of(
                        ExchangeStatus.DISPUTED,
                        ExchangeStatus.VERIFICATION_REQUIRED))
                .getResultList()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ExchangeResponse resolve(
            Long exchangeId,
            Long adminId,
            ResolutionRequest dto) {

        Exchange exchange = exchanges.findById(exchangeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Exchange not found"));

        ExchangeRequest request =
                requests.findByIdForUpdate(
                        exchange.getRequest().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Exchange request not found"));

        entityManager.refresh(exchange);

        if (exchange.getStatus() != ExchangeStatus.DISPUTED
                && exchange.getStatus()
                        != ExchangeStatus.VERIFICATION_REQUIRED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Exchange is not awaiting dispute resolution");
        }

        MaterialListing listing =
                listings.findByIdForUpdate(
                        request.getListing().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Listing not found"));

        BigDecimal agreedQty = exchange.getAgreedQty();

        switch (dto.resolutionType()) {

            case CONFIRMED_COMPLETION -> {

                completeExchange(
                        exchange,
                        listing,
                        agreedQty);
            }

            case QUANTITY_ADJUSTED -> {

                BigDecimal actualQty = dto.adjustedQty();

                if (actualQty == null
                        || actualQty.compareTo(BigDecimal.ZERO) <= 0
                        || actualQty.compareTo(agreedQty) > 0) {

                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Adjusted quantity must be positive "
                            + "and cannot exceed agreed quantity");
                }

                completeExchange(
                        exchange,
                        listing,
                        actualQty);
            }

            case CANCELLED -> {

                movements.save(InventoryMovement.of(
                        listing.getId(),
                        exchange.getId(),
                        MovementType.RELEASE,
                        agreedQty));

                exchange.setStatus(ExchangeStatus.CANCELLED);

                request.setStatus(RequestStatus.CANCELLED);

                requests.save(request);

                movements.flush();

                updateListingStatus(listing);
            }

            case MORE_EVIDENCE_REQUIRED -> {

                exchange.setStatus(
                        ExchangeStatus.VERIFICATION_REQUIRED);
            }

            case OTHER -> {
                // Record the decision without changing inventory.
            }
        }

        exchanges.save(exchange);

        DisputeResolution resolution = new DisputeResolution();

        resolution.setExchangeId(exchangeId);
        resolution.setAdminId(adminId);
        resolution.setResolutionType(dto.resolutionType());

        String notes = dto.resolutionNotes();

        if (dto.adjustedQty() != null
                && dto.resolutionType()
                == com.jugaadly.market.enums.ResolutionType
                        .QUANTITY_ADJUSTED) {

            notes += "\nVerified quantity: "
                    + dto.adjustedQty().toPlainString();
        }

        resolution.setResolutionNotes(notes);

        resolutions.save(resolution);

        notifications.notify(
                request.getBuyer().getId(),
                "Dispute Resolution Update",
                notes,
                "DISPUTE_RESOLUTION",
                exchangeId);

        notifications.notify(
                listing.getSupplier().getId(),
                "Dispute Resolution Update",
                notes,
                "DISPUTE_RESOLUTION",
                exchangeId);

        events.publishEvent(
                RealtimeEvent.transaction(
                        request,
                        exchangeId,
                        "DISPUTE_RESOLUTION_UPDATED"));

        return toResponse(exchange);
    }

    private void completeExchange(
            Exchange exchange,
            MaterialListing listing,
            BigDecimal actualQty) {

        BigDecimal remaining =
                exchange.getAgreedQty().subtract(actualQty);

        movements.save(InventoryMovement.of(
                listing.getId(),
                exchange.getId(),
                MovementType.COMPLETE,
                actualQty));

        if (remaining.compareTo(BigDecimal.ZERO) > 0) {

            movements.save(InventoryMovement.of(
                    listing.getId(),
                    exchange.getId(),
                    MovementType.RELEASE,
                    remaining));
        }

        exchange.setStatus(ExchangeStatus.COMPLETED);

        exchange.setCompletedAt(LocalDateTime.now());

        movements.flush();

        updateListingStatus(listing);
    }

    private ExchangeResponse toResponse(Exchange exchange) {
        HandoverConfirmation supplier = confirmations
                .findByExchangeIdAndParticipantRole(
                        exchange.getId(), ParticipantRole.SUPPLIER)
                .orElse(null);
        HandoverConfirmation buyer = confirmations
                .findByExchangeIdAndParticipantRole(
                        exchange.getId(), ParticipantRole.BUYER)
                .orElse(null);
        return mapper.toResponse(exchange, supplier, buyer);
    }

    private void updateListingStatus(MaterialListing listing) {

        if (listing.getStatus() == ListingStatus.FLAGGED
                || listing.getStatus() == ListingStatus.DEACTIVATED
                || listing.getStatus() == ListingStatus.DRAFT) {

            return;
        }

        Stock stock = inventory.stockOf(listing);

        if (stock.available().compareTo(BigDecimal.ZERO) <= 0) {

            listing.setStatus(ListingStatus.UNAVAILABLE);

        } else if (
                stock.reserved().compareTo(BigDecimal.ZERO) > 0) {

            listing.setStatus(
                    ListingStatus.PARTIALLY_RESERVED);

        } else {

            listing.setStatus(ListingStatus.ACTIVE);
        }

        listings.save(listing);
    }

    @Transactional(readOnly = true)
    public List<DisputeResolution> history(Long exchangeId) {

        return resolutions
                .findByExchangeIdOrderByCreatedAtDesc(exchangeId);
    }
}
