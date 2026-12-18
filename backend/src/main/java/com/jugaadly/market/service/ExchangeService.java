package com.jugaadly.market.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.jugaadly.market.dto.ExchangeResponse;
import com.jugaadly.market.dto.HandoverRequest;
import com.jugaadly.market.dto.ScheduleRequest;
import com.jugaadly.market.dto.Stock;

import com.jugaadly.market.entity.Exchange;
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

import com.jugaadly.market.repository.ExchangeRepository;
import com.jugaadly.market.repository.ExchangeRequestRepository;
import com.jugaadly.market.repository.HandoverConfirmationRepository;
import com.jugaadly.market.repository.InventoryMovementRepository;
import com.jugaadly.market.repository.MaterialListingRepository;

import jakarta.persistence.EntityManager;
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
    private final ApplicationEventPublisher events;
    private final PrivateUploadService privateUploadService;

    // Get all exchanges of logged-in user

    @Transactional(readOnly = true)
    public List<ExchangeResponse> mine(Long userId) {

        return exchanges.findMine(userId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    // Get exchange by ID

    @Transactional(readOnly = true)
    public ExchangeResponse get(Long id, Long userId) {

        Exchange ex = findExchange(id);

        checkParticipant(ex, userId);

        return mapper.toResponse(ex);
    }

    // Schedule material pickup

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ExchangeResponse schedule(
            Long id,
            Long userId,
            ScheduleRequest dto) {

        Exchange ex = lockExchange(id);

        checkParticipant(ex, userId);

        if (ex.getStatus() != ExchangeStatus.SCHEDULE_PENDING
                && ex.getStatus() != ExchangeStatus.SCHEDULED) {

            throw conflict(
                    "Exchange cannot be scheduled in its current status");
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

        notifications.notify(
                otherParty(ex, userId),
                "Pickup Scheduled",
                "The material pickup has been scheduled.",
                "PICKUP_SCHEDULED",
                ex.getId());

        publishUpdate(ex, "PICKUP_SCHEDULED");

        return mapper.toResponse(ex);
    }

    // Existing JSON handover support

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ExchangeResponse handover(
            Long id,
            Long userId,
            HandoverRequest dto) {

        return handover(id, userId, dto, null);
    }

    // Handover with optional proof image

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ExchangeResponse handover(
            Long id,
            Long userId,
            HandoverRequest dto,
            MultipartFile file) {

        Exchange ex = lockExchange(id);

        checkParticipant(ex, userId);

        if (ex.getStatus() != ExchangeStatus.SCHEDULED
                && ex.getStatus() != ExchangeStatus.HANDOVER_PENDING) {

            throw conflict(
                    "Exchange is not ready for handover");
        }

        MaterialListing listing = listings
                .findByIdForUpdate(
                        ex.getRequest().getListing().getId())
                .orElseThrow(() ->
                        notFound("Listing not found"));

        ParticipantRole role;

        if (ex.getRequest().getBuyer().getId().equals(userId)) {

            role = ParticipantRole.BUYER;

        } else {

            role = ParticipantRole.SUPPLIER;
        }

        if (confirmations.existsByExchangeIdAndParticipantRole(
                id, role)) {

            throw conflict(
                    "You have already confirmed the handover");
        }

        BigDecimal actualQty = dto.actualQty();

        if (actualQty == null || actualQty.signum() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Actual quantity must be greater than zero");
        }

        if (actualQty.compareTo(ex.getAgreedQty()) > 0) {

            throw conflict(
                    "Actual quantity cannot exceed agreed quantity");
        }

        // Do not accept arbitrary external proof URLs

        if (dto.proofUrl() != null
                && !dto.proofUrl().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Upload proof using multipart file");
        }

        HandoverConfirmation confirmation =
                new HandoverConfirmation();

        confirmation.setExchangeId(ex.getId());
        confirmation.setConfirmedByUserId(userId);
        confirmation.setParticipantRole(role);
        confirmation.setActualQty(actualQty);
        confirmation.setNotes(dto.notes());

        // Upload proof privately to Cloudinary

        if (file != null && !file.isEmpty()) {

            try {

                Map<String, Object> upload =
                        privateUploadService.upload(
                                file,
                                "jugaadly/handover/" + id
                                        + "/" + userId,
                                false);

                confirmation.setProofUrl(
                        (String) upload.get("public_id"));

            } catch (IOException e) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Proof upload failed",
                        e);
            }

        } else {

            confirmation.setProofUrl(null);
        }

        confirmations.saveAndFlush(confirmation);

        List<HandoverConfirmation> allConfirmations =
                confirmations.findByExchangeId(ex.getId());

        // Wait for the second participant

        if (allConfirmations.size() < 2) {

            ex.setStatus(ExchangeStatus.HANDOVER_PENDING);

            exchanges.save(ex);

            notifications.notify(
                    otherParty(ex, userId),
                    "Handover Confirmation Pending",
                    "The other participant has confirmed the handover. "
                    + "Please submit your confirmation.",
                    "HANDOVER_PENDING",
                    ex.getId());

            publishUpdate(ex, "HANDOVER_PENDING");

            return mapper.toResponse(ex);
        }

        HandoverConfirmation supplierConfirmation =
                confirmations.findByExchangeIdAndParticipantRole(
                        ex.getId(),
                        ParticipantRole.SUPPLIER)
                .orElseThrow(() ->
                        conflict("Supplier confirmation missing"));

        HandoverConfirmation buyerConfirmation =
                confirmations.findByExchangeIdAndParticipantRole(
                        ex.getId(),
                        ParticipantRole.BUYER)
                .orElseThrow(() ->
                        conflict("Buyer confirmation missing"));

        BigDecimal supplierQty =
                supplierConfirmation.getActualQty();

        BigDecimal buyerQty =
                buyerConfirmation.getActualQty();

        // Complete exchange if quantities match

        if (supplierQty.compareTo(buyerQty) == 0) {

            ex.setStatus(ExchangeStatus.COMPLETED);
            ex.setCompletedAt(LocalDateTime.now());

            movements.save(
                    InventoryMovement.of(
                            listing.getId(),
                            ex.getId(),
                            MovementType.COMPLETE,
                            supplierQty));

            BigDecimal leftover =
                    ex.getAgreedQty().subtract(supplierQty);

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

            exchanges.save(ex);

            notifyBoth(
                    ex,
                    "Exchange Completed",
                    "Both participants have confirmed the handover. "
                    + "The exchange is completed successfully.",
                    "EXCHANGE_COMPLETED");

            publishUpdate(ex, "EXCHANGE_COMPLETED");

        } else {

            // Quantity mismatch creates a dispute

            ex.setStatus(ExchangeStatus.DISPUTED);

            exchanges.save(ex);

            notifyBoth(
                    ex,
                    "Exchange Disputed",
                    "The confirmed quantities do not match. "
                    + "The exchange requires admin review.",
                    "EXCHANGE_DISPUTED");

            publishUpdate(ex, "EXCHANGE_DISPUTED");
        }

        return mapper.toResponse(ex);
    }

    // Secure handover proof retrieval

    @Transactional(readOnly = true)
    public String getHandoverProof(
            Long exchangeId,
            Long userId,
            ParticipantRole role,
            boolean admin) {

        Exchange ex = findExchange(exchangeId);

        if (!admin) {
            checkParticipant(ex, userId);
        }

        HandoverConfirmation confirmation =
                confirmations.findByExchangeIdAndParticipantRole(
                        exchangeId, role)
                .orElseThrow(() ->
                        notFound("Handover confirmation not found"));

        String publicId = confirmation.getProofUrl();

        String expectedPrefix =
                "jugaadly/handover/" + exchangeId + "/"
                + confirmation.getConfirmedByUserId() + "/";

        if (publicId == null ||
                !publicId.startsWith(expectedPrefix)) {

            throw notFound("Private handover proof not found");
        }

        return privateUploadService.downloadUrl(
                publicId, "image");
    }

    // Cancel exchange

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ExchangeResponse cancel(Long id, Long userId) {

        Exchange ex = lockExchange(id);

        checkParticipant(ex, userId);

        if (ex.getStatus() != ExchangeStatus.SCHEDULE_PENDING
                && ex.getStatus() != ExchangeStatus.SCHEDULED) {

            throw conflict(
                    "Exchange cannot be cancelled in its current status");
        }

        if (!confirmations.findByExchangeId(id).isEmpty()) {

            throw conflict(
                    "Exchange cannot be cancelled after handover confirmation");
        }

        MaterialListing listing = listings
                .findByIdForUpdate(
                        ex.getRequest().getListing().getId())
                .orElseThrow(() ->
                        notFound("Listing not found"));

        movements.save(
                InventoryMovement.of(
                        listing.getId(),
                        ex.getId(),
                        MovementType.RELEASE,
                        ex.getAgreedQty()));

        movements.flush();

        ex.setStatus(ExchangeStatus.CANCELLED);

        ex.getRequest().setStatus(RequestStatus.CANCELLED);

        requests.save(ex.getRequest());

        updateListingStatus(listing);

        exchanges.save(ex);

        notifications.notify(
                otherParty(ex, userId),
                "Exchange Cancelled",
                "The exchange has been cancelled. "
                + "Reserved inventory has been released.",
                "EXCHANGE_CANCELLED",
                ex.getId());

        publishUpdate(ex, "EXCHANGE_CANCELLED");

        return mapper.toResponse(ex);
    }

    // Update listing status using inventory ledger

    private void updateListingStatus(
            MaterialListing listing) {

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

    private Exchange findExchange(Long id) {

        return exchanges.findById(id)
                .orElseThrow(() ->
                        notFound("Exchange not found"));
    }

    private Exchange lockExchange(Long id) {

        Exchange ex = findExchange(id);

        requests.findByIdForUpdate(
                ex.getRequest().getId())
                .orElseThrow(() ->
                        notFound("Exchange request not found"));

        entityManager.refresh(ex);

        return ex;
    }

    // Verify exchange participant

    private void checkParticipant(
            Exchange ex,
            Long userId) {

        if (!ex.getRequest().isParticipant(userId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not a participant in this exchange");
        }
    }

    private Long otherParty(
            Exchange ex,
            Long userId) {

        Long buyerId =
                ex.getRequest().getBuyer().getId();

        Long supplierId =
                ex.getRequest().getListing()
                        .getSupplier().getId();

        if (buyerId.equals(userId)) {

            return supplierId;
        }

        return buyerId;
    }

    // Notify both buyer and supplier

    private void notifyBoth(
            Exchange ex,
            String title,
            String message,
            String eventType) {

        Long buyerId =
                ex.getRequest().getBuyer().getId();

        Long supplierId =
                ex.getRequest().getListing()
                        .getSupplier().getId();

        notifications.notify(
                buyerId,
                title,
                message,
                eventType,
                ex.getId());

        notifications.notify(
                supplierId,
                title,
                message,
                eventType,
                ex.getId());
    }

    // Publish WebSocket transaction updates

    private void publishUpdate(
            Exchange ex,
            String reason) {

        events.publishEvent(
                RealtimeEvent.transaction(
                        ex.getRequest(),
                        ex.getId(),
                        reason));
    }

    private ResponseStatusException notFound(
            String message) {

        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                message);
    }

    private ResponseStatusException conflict(
            String message) {

        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                message);
    }
}