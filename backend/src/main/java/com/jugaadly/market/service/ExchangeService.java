package com.jugaadly.market.service;

import java.math.BigDecimal;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.EntityManager;

import com.jugaadly.market.entity.Exchange;
import com.jugaadly.market.entity.ExchangeRequest;
import com.jugaadly.market.entity.MaterialListing;
import com.jugaadly.market.entity.HandoverConfirmation;
import com.jugaadly.market.entity.InventoryMovement;

import com.jugaadly.market.dto.ExchangeResponse;
import com.jugaadly.market.dto.ScheduleRequest;
import com.jugaadly.market.dto.HandoverRequest;
import com.jugaadly.market.dto.Stock;

import com.jugaadly.market.enums.ExchangeStatus;
import com.jugaadly.market.enums.RequestStatus;
import com.jugaadly.market.enums.ParticipantRole;
import com.jugaadly.market.enums.MovementType;
import com.jugaadly.market.enums.ListingStatus;

import com.jugaadly.market.repository.ExchangeRepository;
import com.jugaadly.market.repository.ExchangeRequestRepository;
import com.jugaadly.market.repository.MaterialListingRepository;
import com.jugaadly.market.repository.HandoverConfirmationRepository;
import com.jugaadly.market.repository.InventoryMovementRepository;

import com.jugaadly.market.mapper.ExchangeMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExchangeService {

    private final ExchangeRepository exchanges;
    private final ExchangeRequestRepository requests;
    private final MaterialListingRepository listings;
    private final HandoverConfirmationRepository confirmations;
    private final InventoryMovementRepository movements;
    private final InventoryService inventory;
    private final ExchangeMapper mapper;
    private final EntityManager entityManager;
    private final NotificationService notifications;
    private final PrivateUploadService privateUploadService;

    // View all exchanges of logged-in user

    @Transactional(readOnly = true)
    public List<ExchangeResponse> mine(Long userId) {

        return exchanges.findMine(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // View a particular exchange

    @Transactional(readOnly = true)
    public ExchangeResponse get(Long id, Long userId) {

        Exchange ex = findExchange(id);

        checkParticipant(ex, userId);

        return toResponse(ex);
    }

    // Schedule pickup

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ExchangeResponse schedule(
            Long id,
            Long userId,
            ScheduleRequest dto) {

        Exchange ex = lockExchange(id);

        checkParticipant(ex, userId);

        if (!ex.getRequest().getListing().getSupplier().getId()
                .equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only the supplier can schedule or update pickup");
        }

        if (ex.getStatus() != ExchangeStatus.SCHEDULE_PENDING
                && ex.getStatus() != ExchangeStatus.SCHEDULED) {

            throw conflict("Exchange cannot be scheduled");
        }

        if (dto.pickupSlot() == null
                || !dto.pickupSlot().isAfter(LocalDateTime.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Pickup slot must be in the future");
        }

        ex.setPickupSlot(dto.pickupSlot());
        ex.setCollectionLocation(dto.collectionLocation());
        ex.setStatus(ExchangeStatus.SCHEDULED);

        exchanges.save(ex);

        Long buyerId = ex.getRequest().getBuyer().getId();
        notifications.create(buyerId, "Pickup schedule updated",
                "Pickup for " + ex.getRequest().getListing().getTitle()
                        + " is scheduled for " + dto.pickupSlot() + ".",
                "PICKUP_SCHEDULE_UPDATED", ex.getRequest().getId());

        return toResponse(ex);
    }

    // Confirm handover

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ExchangeResponse handover(
            Long id,
            Long userId,
            HandoverRequest dto) {

        return handover(id, userId, dto, null);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ExchangeResponse handover(
            Long id,
            Long userId,
            HandoverRequest dto,
            MultipartFile proofFile) {

        Exchange ex = lockExchange(id);

        checkParticipant(ex, userId);

        if (ex.getStatus() != ExchangeStatus.SCHEDULED
                && ex.getStatus() != ExchangeStatus.HANDOVER_PENDING) {

            throw conflict(
                    "Exchange is not open for handover");
        }

        ExchangeRequest request = ex.getRequest();

        MaterialListing listing = listings
                .findByIdForUpdate(
                        request.getListing().getId())
                .orElseThrow(() -> notFound("Listing not found"));

        ParticipantRole role;

        if (request.getBuyer().getId().equals(userId)) {

            role = ParticipantRole.BUYER;

        } else {

            role = ParticipantRole.SUPPLIER;
        }

        if (confirmations.existsByExchangeIdAndParticipantRole(
                id, role)) {

            throw conflict(
                    "You have already confirmed the handover");
        }

        if (dto.actualQty() == null
                || dto.actualQty().signum() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Actual quantity must be positive");
        }

        if (dto.actualQty().compareTo(ex.getAgreedQty()) > 0) {

            throw conflict(
                    "Actual quantity cannot exceed agreed quantity");
        }

        if (dto.proofUrl() != null && !dto.proofUrl().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Upload proof using the secure multipart file field");
        }

        HandoverConfirmation confirmation =
                new HandoverConfirmation();

        confirmation.setExchangeId(id);
        confirmation.setConfirmedByUserId(userId);
        confirmation.setParticipantRole(role);
        confirmation.setActualQty(dto.actualQty());
        confirmation.setNotes(dto.notes());
        if (proofFile != null && !proofFile.isEmpty()) {
            try {
                Map<String, Object> upload = privateUploadService.upload(
                        proofFile,
                        "jugaadly/handover/" + id + "/" + userId,
                        false);
                confirmation.setProofUrl((String) upload.get("public_id"));
            } catch (IOException failure) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Handover proof upload failed",
                        failure);
            }
        } else {
            confirmation.setProofUrl(null);
        }

        confirmations.saveAndFlush(confirmation);

        List<HandoverConfirmation> all =
                confirmations.findByExchangeId(id);

        // First participant confirmation

        if (all.size() == 1) {

            ex.setStatus(ExchangeStatus.HANDOVER_PENDING);

            exchanges.save(ex);

            Long recipientId = role == ParticipantRole.BUYER
                    ? request.getListing().getSupplier().getId()
                    : request.getBuyer().getId();
            notifications.create(recipientId, "Confirmation received",
                    (role == ParticipantRole.BUYER ? "Buyer" : "Supplier")
                            + " confirmed the exchange handover.",
                    role == ParticipantRole.BUYER
                            ? "RECEIPT_CONFIRMED" : "HANDOVER_CONFIRMED",
                    request.getId());

            return toResponse(ex);
        }

        // Both participants confirmed

        HandoverConfirmation supplier = confirmations
                .findByExchangeIdAndParticipantRole(
                        id, ParticipantRole.SUPPLIER)
                .orElseThrow(() ->
                        conflict("Supplier confirmation missing"));

        HandoverConfirmation buyer = confirmations
                .findByExchangeIdAndParticipantRole(
                        id, ParticipantRole.BUYER)
                .orElseThrow(() ->
                        conflict("Buyer confirmation missing"));

        BigDecimal supplierQty = supplier.getActualQty();
        BigDecimal buyerQty = buyer.getActualQty();

        if (supplierQty.compareTo(buyerQty) == 0) {

            ex.setStatus(ExchangeStatus.COMPLETED);
            ex.setCompletedAt(LocalDateTime.now());

            movements.save(
                    InventoryMovement.of(
                            listing.getId(),
                            ex.getId(),
                            MovementType.COMPLETE,
                            supplierQty));

            BigDecimal leftover = ex.getAgreedQty()
                    .subtract(supplierQty);

            if (leftover.signum() > 0) {

                movements.save(
                        InventoryMovement.of(
                                listing.getId(),
                                ex.getId(),
                                MovementType.RELEASE,
                                leftover));
            }

            movements.flush();

            updateListingStatus(listing);

        } else {

            ex.setStatus(ExchangeStatus.DISPUTED);
        }

        exchanges.save(ex);

        String eventTitle = ex.getStatus() == ExchangeStatus.COMPLETED
                ? "Exchange completed" : "Exchange quantity disputed";
        String eventMessage = ex.getStatus() == ExchangeStatus.COMPLETED
                ? "The exchange for " + listing.getTitle() + " is complete."
                : "The confirmed quantities differ for " + listing.getTitle()
                        + ". The exchange is marked disputed.";
        String eventType = ex.getStatus() == ExchangeStatus.COMPLETED
                ? "EXCHANGE_COMPLETED" : "EXCHANGE_DISPUTED";
        notifications.create(request.getBuyer().getId(), eventTitle,
                eventMessage, eventType, request.getId());
        notifications.create(listing.getSupplier().getId(), eventTitle,
                eventMessage, eventType, request.getId());

        return toResponse(ex);
    }

    @Transactional(readOnly = true)
    public String getHandoverProof(
            Long exchangeId,
            Long userId,
            ParticipantRole role,
            boolean admin) {
        Exchange exchange = findExchange(exchangeId);
        if (!admin) checkParticipant(exchange, userId);

        HandoverConfirmation confirmation = confirmations
                .findByExchangeIdAndParticipantRole(exchangeId, role)
                .orElseThrow(() -> notFound("Handover confirmation not found"));
        String publicId = confirmation.getProofUrl();
        String expectedPrefix = "jugaadly/handover/" + exchangeId + "/"
                + confirmation.getConfirmedByUserId() + "/";
        if (publicId == null || !publicId.startsWith(expectedPrefix)) {
            throw notFound("Private handover proof not found");
        }
        return privateUploadService.downloadUrl(publicId, "image");
    }

    // Cancel exchange before handover

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ExchangeResponse cancel(Long id, Long userId) {

        Exchange ex = lockExchange(id);

        checkParticipant(ex, userId);

        if (ex.getStatus() != ExchangeStatus.SCHEDULE_PENDING
                && ex.getStatus() != ExchangeStatus.SCHEDULED) {

            throw conflict(
                    "Exchange cannot be cancelled at this stage");
        }

        if (!confirmations.findByExchangeId(id).isEmpty()) {

            throw conflict(
                    "Handover has already started");
        }

        ExchangeRequest request = ex.getRequest();

        MaterialListing listing = listings
                .findByIdForUpdate(
                        request.getListing().getId())
                .orElseThrow(() ->
                        notFound("Listing not found"));

        movements.save(
                InventoryMovement.of(
                        listing.getId(),
                        ex.getId(),
                        MovementType.RELEASE,
                        ex.getAgreedQty()));

        ex.setStatus(ExchangeStatus.CANCELLED);
        request.setStatus(RequestStatus.CANCELLED);

        movements.flush();

        updateListingStatus(listing);

        requests.save(request);
        exchanges.save(ex);

        Long otherParticipant = request.getBuyer().getId().equals(userId)
                ? listing.getSupplier().getId() : request.getBuyer().getId();
        notifications.create(otherParticipant, "Exchange cancelled",
                "Exchange #" + ex.getId() + " was cancelled.",
                "EXCHANGE_CANCELLED", request.getId());

        return toResponse(ex);
    }

    // Update listing status based on inventory

    private void updateListingStatus(MaterialListing listing) {

        // Preserve manually moderated or deactivated listings

        if (listing.getStatus() == ListingStatus.FLAGGED
                || listing.getStatus() == ListingStatus.DEACTIVATED
                || listing.getStatus() == ListingStatus.DRAFT) {

            return;
        }

        Stock stock = inventory.stockOf(listing);

        if (stock.available().signum() <= 0) {

            listing.setStatus(ListingStatus.UNAVAILABLE);

        } else if (stock.reserved().signum() > 0) {

            listing.setStatus(
                    ListingStatus.PARTIALLY_RESERVED);

        } else {

            listing.setStatus(ListingStatus.ACTIVE);
        }

        listings.save(listing);
    }

    // Find exchange

    private Exchange findExchange(Long id) {

        return exchanges.findById(id)
                .orElseThrow(() ->
                        notFound("Exchange not found"));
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

    // Lock parent request before modifying exchange

    private Exchange lockExchange(Long id) {

        Exchange ex = findExchange(id);

        requests.findByIdForUpdate(
                ex.getRequest().getId())
                .orElseThrow(() ->
                        notFound("Exchange request not found"));

        entityManager.refresh(ex);

        return ex;
    }

    // Participant authorization

    private void checkParticipant(
            Exchange ex, Long userId) {

        if (!ex.getRequest().isParticipant(userId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not a participant in this exchange");
        }
    }

    private ResponseStatusException notFound(String message) {

        return new ResponseStatusException(
                HttpStatus.NOT_FOUND, message);
    }

    private ResponseStatusException conflict(String message) {

        return new ResponseStatusException(
                HttpStatus.CONFLICT, message);
    }
}
