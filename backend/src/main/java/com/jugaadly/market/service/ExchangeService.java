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
    public ExchangeResponse get(
            Long id,
            Long userId) {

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


        // Validate exchange status

        if (ex.getStatus() != ExchangeStatus.SCHEDULE_PENDING

                && ex.getStatus() != ExchangeStatus.SCHEDULED) {

            throw conflict(
                    "Exchange cannot be scheduled in its current status");
        }


        // Validate pickup time

        if (dto.pickupSlot() == null

                || !dto.pickupSlot().isAfter(LocalDateTime.now())) {

            throw new ResponseStatusException(

                    HttpStatus.BAD_REQUEST,

                    "Pickup slot must be in the future");
        }


        // Update pickup details

        ex.setPickupSlot(dto.pickupSlot());

        ex.setCollectionLocation(dto.collectionLocation());

        ex.setStatus(ExchangeStatus.SCHEDULED);

        exchanges.save(ex);


        // Notify other participant

        notifications.notify(

                otherParty(ex, userId),

                "Pickup Scheduled",

                "The material pickup has been scheduled.",

                "PICKUP_SCHEDULED",

                ex.getId());


        // Publish real-time event

        publishUpdate(ex, "PICKUP_SCHEDULED");

        return mapper.toResponse(ex);
    }


    // Confirm material handover

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ExchangeResponse handover(
            Long id,
            Long userId,
            HandoverRequest dto) {

        Exchange ex = lockExchange(id);

        checkParticipant(ex, userId);


        // Validate exchange status

        if (ex.getStatus() != ExchangeStatus.SCHEDULED

                && ex.getStatus() != ExchangeStatus.HANDOVER_PENDING) {

            throw conflict(
                    "Exchange is not ready for handover");
        }


        // Lock material listing

        MaterialListing listing = listings

                .findByIdForUpdate(
                        ex.getRequest().getListing().getId())

                .orElseThrow(() ->
                        notFound("Listing not found"));


        // Identify participant role

        ParticipantRole role;

        if (ex.getRequest().getBuyer().getId().equals(userId)) {

            role = ParticipantRole.BUYER;

        } else {

            role = ParticipantRole.SUPPLIER;
        }


        // Prevent duplicate handover confirmation

        if (confirmations.existsByExchangeIdAndParticipantRole(
                id, role)) {

            throw conflict(
                    "You have already confirmed the handover");
        }


        // Validate actual quantity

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


        // Create handover confirmation

        HandoverConfirmation confirmation =
                new HandoverConfirmation();

        confirmation.setExchangeId(ex.getId());

        confirmation.setConfirmedByUserId(userId);

        confirmation.setParticipantRole(role);

        confirmation.setActualQty(actualQty);

        confirmation.setNotes(dto.notes());

        confirmation.setProofUrl(dto.proofUrl());

        confirmations.saveAndFlush(confirmation);


        // Retrieve all confirmations

        List<HandoverConfirmation> allConfirmations =

                confirmations.findByExchangeId(ex.getId());


        // First participant confirmation

        if (allConfirmations.size() < 2) {

            ex.setStatus(ExchangeStatus.HANDOVER_PENDING);

            exchanges.save(ex);


            // Notify other participant

            notifications.notify(

                    otherParty(ex, userId),

                    "Handover Confirmation Pending",

                    "The other participant has confirmed the handover. "
                    + "Please submit your confirmation.",

                    "HANDOVER_PENDING",

                    ex.getId());


            // Publish real-time event

            publishUpdate(ex, "HANDOVER_PENDING");

            return mapper.toResponse(ex);
        }


        // Retrieve supplier confirmation

        HandoverConfirmation supplierConfirmation =

                confirmations.findByExchangeIdAndParticipantRole(

                        ex.getId(),

                        ParticipantRole.SUPPLIER)

                .orElseThrow(() ->
                        conflict("Supplier confirmation missing"));


        // Retrieve buyer confirmation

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


        // Compare confirmed quantities

        if (supplierQty.compareTo(buyerQty) == 0) {


            // Complete exchange

            ex.setStatus(ExchangeStatus.COMPLETED);

            ex.setCompletedAt(LocalDateTime.now());


            // Convert reserved inventory into exchanged inventory

            movements.save(

                    InventoryMovement.of(

                            listing.getId(),

                            ex.getId(),

                            MovementType.COMPLETE,

                            supplierQty));


            // Release remaining reserved quantity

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


            // Update material listing status

            updateListingStatus(listing);

            exchanges.save(ex);


            // Notify both participants

            notifyBoth(

                    ex,

                    "Exchange Completed",

                    "Both participants have confirmed the handover. "
                    + "The exchange is completed successfully.",

                    "EXCHANGE_COMPLETED");


            // Publish real-time event

            publishUpdate(ex, "EXCHANGE_COMPLETED");

        } else {


            // Quantity mismatch: create dispute

            ex.setStatus(ExchangeStatus.DISPUTED);

            exchanges.save(ex);


            // Notify both participants

            notifyBoth(

                    ex,

                    "Exchange Disputed",

                    "The confirmed quantities do not match. "
                    + "The exchange requires admin review.",

                    "EXCHANGE_DISPUTED");


            // Publish real-time event

            publishUpdate(ex, "EXCHANGE_DISPUTED");
        }

        return mapper.toResponse(ex);
    }


    // Cancel exchange

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ExchangeResponse cancel(
            Long id,
            Long userId) {

        Exchange ex = lockExchange(id);

        checkParticipant(ex, userId);


        // Validate cancellation status

        if (ex.getStatus() != ExchangeStatus.SCHEDULE_PENDING

                && ex.getStatus() != ExchangeStatus.SCHEDULED) {

            throw conflict(
                    "Exchange cannot be cancelled in its current status");
        }


        // Prevent cancellation after handover confirmation

        if (!confirmations.findByExchangeId(id).isEmpty()) {

            throw conflict(
                    "Exchange cannot be cancelled after handover confirmation");
        }


        // Lock material listing

        MaterialListing listing = listings

                .findByIdForUpdate(
                        ex.getRequest().getListing().getId())

                .orElseThrow(() ->
                        notFound("Listing not found"));


        // Release reserved inventory

        movements.save(

                InventoryMovement.of(

                        listing.getId(),

                        ex.getId(),

                        MovementType.RELEASE,

                        ex.getAgreedQty()));

        movements.flush();


        // Cancel exchange

        ex.setStatus(ExchangeStatus.CANCELLED);


        // Cancel associated exchange request

        ex.getRequest().setStatus(RequestStatus.CANCELLED);

        requests.save(ex.getRequest());


        // Restore listing availability

        updateListingStatus(listing);

        exchanges.save(ex);


        // Notify other participant

        notifications.notify(

                otherParty(ex, userId),

                "Exchange Cancelled",

                "The exchange has been cancelled. "
                + "Reserved inventory has been released.",

                "EXCHANGE_CANCELLED",

                ex.getId());


        // Publish real-time event

        publishUpdate(ex, "EXCHANGE_CANCELLED");

        return mapper.toResponse(ex);
    }


    // Update listing status according to inventory

    private void updateListingStatus(
            MaterialListing listing) {


        // Preserve manually controlled listing statuses

        if (listing.getStatus() == ListingStatus.FLAGGED

                || listing.getStatus() == ListingStatus.DEACTIVATED

                || listing.getStatus() == ListingStatus.DRAFT) {

            return;
        }


        Stock stock = inventory.stockOf(listing);

        if (stock.available().signum() <= 0) {

            listing.setStatus(ListingStatus.UNAVAILABLE);

        } else if (stock.reserved().signum() > 0) {

            listing.setStatus(ListingStatus.PARTIALLY_RESERVED);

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


    // Lock parent request to prevent concurrent updates

    private Exchange lockExchange(Long id) {

        Exchange ex = findExchange(id);

        requests.findByIdForUpdate(
                ex.getRequest().getId())

                .orElseThrow(() ->
                        notFound("Exchange request not found"));

        entityManager.refresh(ex);

        return ex;
    }


    // Check participant authorization

    private void checkParticipant(
            Exchange ex,
            Long userId) {

        if (!ex.getRequest().isParticipant(userId)) {

            throw new ResponseStatusException(

                    HttpStatus.FORBIDDEN,

                    "You are not a participant in this exchange");
        }
    }


    // Identify other participant

    private Long otherParty(
            Exchange ex,
            Long userId) {

        Long buyerId =
                ex.getRequest().getBuyer().getId();

        Long supplierId =
                ex.getRequest().getListing().getSupplier().getId();

        if (buyerId.equals(userId)) {

            return supplierId;
        }

        return buyerId;
    }


    // Send notification to both participants

    private void notifyBoth(
            Exchange ex,
            String title,
            String message,
            String eventType) {

        Long buyerId =
                ex.getRequest().getBuyer().getId();

        Long supplierId =
                ex.getRequest().getListing().getSupplier().getId();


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


    // Publish real-time transaction update

    private void publishUpdate(
            Exchange ex,
            String reason) {

        events.publishEvent(

                RealtimeEvent.transaction(

                        ex.getRequest(),

                        ex.getId(),

                        reason));
    }


    // 404 exception

    private ResponseStatusException notFound(
            String message) {

        return new ResponseStatusException(

                HttpStatus.NOT_FOUND,

                message);
    }


    // 409 exception

    private ResponseStatusException conflict(
            String message) {

        return new ResponseStatusException(

                HttpStatus.CONFLICT,

                message);
    }
}