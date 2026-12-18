package com.jugaadly.market.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.jugaadly.market.dto.CounterOfferDto;
import com.jugaadly.market.dto.CreateRequestDto;
import com.jugaadly.market.dto.ExchangeResponse;
import com.jugaadly.market.dto.OfferResponse;
import com.jugaadly.market.dto.RequestResponse;

import com.jugaadly.market.entity.Exchange;
import com.jugaadly.market.entity.ExchangeRequest;
import com.jugaadly.market.entity.InventoryMovement;
import com.jugaadly.market.entity.MaterialListing;
import com.jugaadly.market.entity.OfferHistory;
import com.jugaadly.market.entity.User;

import com.jugaadly.market.enums.ExchangeStatus;
import com.jugaadly.market.enums.ListingStatus;
import com.jugaadly.market.enums.MovementType;
import com.jugaadly.market.enums.OfferStatus;
import com.jugaadly.market.enums.RequestStatus;

import com.jugaadly.market.event.RealtimeEvent;
import com.jugaadly.market.mapper.ExchangeMapper;

import com.jugaadly.market.repository.ExchangeRepository;
import com.jugaadly.market.repository.ExchangeRequestRepository;
import com.jugaadly.market.repository.InventoryMovementRepository;
import com.jugaadly.market.repository.MaterialListingRepository;
import com.jugaadly.market.repository.OfferHistoryRepository;
import com.jugaadly.market.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExchangeRequestService {

    private final ExchangeRequestRepository requests;
    private final OfferHistoryRepository offers;
    private final ExchangeRepository exchanges;
    private final MaterialListingRepository listings;
    private final UserRepository users;
    private final InventoryMovementRepository movements;
    private final InventoryService inventory;
    private final ExchangeMapper exchangeMapper;
    private final NotificationService notifications;
    private final ApplicationEventPublisher events;


    // Create exchange request

    @Transactional
    public RequestResponse create(
            Long listingId,
            Long buyerId,
            CreateRequestDto dto) {

        MaterialListing listing = listings
                .findById(listingId)
                .orElseThrow(() ->
                        notFound("Listing not found"));

        checkListingAvailable(listing);

        if (listing.getSupplier().getId().equals(buyerId)) {

            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "You cannot request your own listing");
        }

        checkQuantity(
                dto.quantity(),
                inventory.stockOf(listing).available());

        User buyer = users.findById(buyerId)
                .orElseThrow(() ->
                        notFound("Buyer not found"));


        ExchangeRequest r = new ExchangeRequest();

        r.setListing(listing);
        r.setBuyer(buyer);
        r.setRequestedQty(dto.quantity());
        r.setStatus(RequestStatus.PENDING);

        requests.saveAndFlush(r);


        // Create initial offer

        OfferHistory offer = new OfferHistory();

        offer.setRequestId(r.getId());
        offer.setOfferedByUserId(buyerId);
        offer.setOfferedQty(dto.quantity());
        offer.setTerms(dto.terms());
        offer.setResponseStatus(OfferStatus.PENDING);
        offer.setOfferVersion(1);

        offers.saveAndFlush(offer);


        // Notify supplier

        notifications.notify(
                listing.getSupplier().getId(),
                "New Exchange Request",
                "A buyer has requested material from your listing.",
                "REQUEST_CREATED",
                r.getId());


        // Publish real-time transaction event

        events.publishEvent(
                RealtimeEvent.transaction(
                        r,
                        null,
                        "REQUEST_CREATED"));

        return toResponse(r);
    }


    // Get buyer's requests

    @Transactional(readOnly = true)
    public List<RequestResponse> mine(Long buyerId) {

        return requests
                .findByBuyerIdOrderByCreatedAtDesc(buyerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }


    // Get supplier's incoming requests

    @Transactional(readOnly = true)
    public List<RequestResponse> incoming(Long supplierId) {

        return requests
                .findByListingSupplierIdOrderByCreatedAtDesc(
                        supplierId)
                .stream()
                .map(this::toResponse)
                .toList();
    }


    // Get offer history

    @Transactional(readOnly = true)
    public List<OfferResponse> history(
            Long requestId,
            Long userId) {

        ExchangeRequest r = requests
                .findById(requestId)
                .orElseThrow(() ->
                        notFound("Exchange request not found"));

        checkParticipant(r, userId);

        return offers
                .findByRequestIdOrderByOfferVersionAsc(
                        requestId)
                .stream()
                .map(this::toOfferResponse)
                .toList();
    }


    // Create counter-offer

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public OfferResponse counter(
            Long requestId,
            Long userId,
            CounterOfferDto dto) {

        ExchangeRequest r = requests
                .findByIdForUpdate(requestId)
                .orElseThrow(() ->
                        notFound("Exchange request not found"));

        checkParticipant(r, userId);
        checkOpen(r);


        // Lock listing

        MaterialListing listing = listings
                .findByIdForUpdate(r.getListing().getId())
                .orElseThrow(() ->
                        notFound("Listing not found"));

        checkListingAvailable(listing);


        // Get latest offer

        OfferHistory previous = offers
                .findTopByRequestIdOrderByOfferVersionDesc(
                        requestId)
                .orElseThrow(() ->
                        notFound("Offer not found"));

        if (previous.getResponseStatus()
                != OfferStatus.PENDING) {

            throw conflict("Offer is no longer pending");
        }

        if (previous.getOfferedByUserId().equals(userId)) {

            throw conflict(
                    "You cannot counter your own offer");
        }

        checkQuantity(
                dto.quantity(),
                inventory.stockOf(listing).available());


        // Supersede previous offer

        previous.setResponseStatus(OfferStatus.SUPERSEDED);

        offers.save(previous);


        // Create new offer

        OfferHistory offer = new OfferHistory();

        offer.setRequestId(requestId);
        offer.setOfferedByUserId(userId);
        offer.setOfferedQty(dto.quantity());
        offer.setTerms(dto.terms());
        offer.setResponseStatus(OfferStatus.PENDING);
        offer.setOfferVersion(
                previous.getOfferVersion() + 1);

        offers.saveAndFlush(offer);


        // Update request status

        r.setStatus(RequestStatus.COUNTERED);

        requests.save(r);


        // Notify other participant

        notifications.notify(
                otherParty(r, userId),
                "New Counter Offer",
                "A new counter-offer has been submitted.",
                "COUNTER_OFFER",
                r.getId());


        // Publish real-time transaction event

        events.publishEvent(
                RealtimeEvent.transaction(
                        r,
                        null,
                        "COUNTER_OFFER_CREATED"));

        return toOfferResponse(offer);
    }


    // Accept offer

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ExchangeResponse acceptOffer(
            Long requestId,
            Long offerId,
            Long userId) {

        ExchangeRequest r = requests
                .findByIdForUpdate(requestId)
                .orElseThrow(() ->
                        notFound("Exchange request not found"));

        checkParticipant(r, userId);
        checkOpen(r);


        // Lock listing

        MaterialListing listing = listings
                .findByIdForUpdate(r.getListing().getId())
                .orElseThrow(() ->
                        notFound("Listing not found"));

        checkListingAvailable(listing);


        // Find offer

        OfferHistory offer = offers
                .findById(offerId)
                .filter(o ->
                        o.getRequestId().equals(requestId))
                .orElseThrow(() ->
                        notFound("Offer not found"));

        if (offer.getResponseStatus()
                != OfferStatus.PENDING) {

            throw conflict("Offer is no longer pending");
        }

        if (offer.getOfferedByUserId().equals(userId)) {

            throw conflict(
                    "You cannot accept your own offer");
        }


        // Prevent duplicate exchange

        if (exchanges.findByRequestId(requestId).isPresent()) {

            throw conflict(
                    "Exchange already exists for this request");
        }


        // Validate inventory

        BigDecimal agreedQty = offer.getOfferedQty();

        checkQuantity(
                agreedQty,
                inventory.stockOf(listing).available());


        // Accept offer

        offer.setResponseStatus(OfferStatus.ACCEPTED);

        offers.save(offer);


        // Accept request

        r.setStatus(RequestStatus.ACCEPTED);

        requests.save(r);


        // Create exchange

        Exchange ex = new Exchange();

        ex.setRequest(r);
        ex.setAgreedQty(agreedQty);
        ex.setStatus(ExchangeStatus.SCHEDULE_PENDING);

        exchanges.saveAndFlush(ex);


        // Reserve inventory

        movements.save(
                InventoryMovement.of(
                        listing.getId(),
                        ex.getId(),
                        MovementType.RESERVE,
                        agreedQty));

        movements.flush();


        // Update listing status

        BigDecimal available =
                inventory.stockOf(listing).available();

        if (available.signum() <= 0) {

            listing.setStatus(ListingStatus.UNAVAILABLE);

        } else {

            listing.setStatus(
                    ListingStatus.PARTIALLY_RESERVED);
        }

        listings.save(listing);


        // Notify other participant

        notifications.notify(
                otherParty(r, userId),
                "Offer Accepted",
                "Your offer has been accepted. "
                + "You can now schedule the pickup.",
                "OFFER_ACCEPTED",
                r.getId());


        // Publish real-time transaction event

        events.publishEvent(
                RealtimeEvent.transaction(
                        r,
                        ex.getId(),
                        "OFFER_ACCEPTED"));

        return exchangeMapper.toResponse(ex);
    }


    // Reject offer

    @Transactional
    public RequestResponse rejectOffer(
            Long requestId,
            Long offerId,
            Long userId) {

        ExchangeRequest r = requests
                .findByIdForUpdate(requestId)
                .orElseThrow(() ->
                        notFound("Exchange request not found"));

        checkParticipant(r, userId);
        checkOpen(r);


        // Find offer

        OfferHistory offer = offers
                .findById(offerId)
                .filter(o ->
                        o.getRequestId().equals(requestId))
                .orElseThrow(() ->
                        notFound("Offer not found"));

        if (offer.getResponseStatus()
                != OfferStatus.PENDING) {

            throw conflict("Offer is no longer pending");
        }

        if (offer.getOfferedByUserId().equals(userId)) {

            throw conflict(
                    "You cannot reject your own offer");
        }


        // Reject offer

        offer.setResponseStatus(OfferStatus.REJECTED);

        offers.save(offer);


        // Reject request

        r.setStatus(RequestStatus.REJECTED);

        requests.save(r);


        // Notify other participant

        notifications.notify(
                otherParty(r, userId),
                "Offer Rejected",
                "Your exchange offer has been rejected.",
                "OFFER_REJECTED",
                r.getId());


        // Publish real-time transaction event

        events.publishEvent(
                RealtimeEvent.transaction(
                        r,
                        null,
                        "OFFER_REJECTED"));

        return toResponse(r);
    }


    // Identify other participant

    private Long otherParty(
            ExchangeRequest r,
            Long userId) {

        Long buyerId = r.getBuyer().getId();

        Long supplierId =
                r.getListing().getSupplier().getId();

        if (buyerId.equals(userId)) {

            return supplierId;
        }

        return buyerId;
    }


    // Check participant authorization

    private void checkParticipant(
            ExchangeRequest r,
            Long userId) {

        if (!r.isParticipant(userId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not a participant in this request");
        }
    }


    // Check whether request is open

    private void checkOpen(ExchangeRequest r) {

        if (r.getStatus() != RequestStatus.PENDING

                && r.getStatus() != RequestStatus.COUNTERED) {

            throw conflict("Request is no longer open");
        }
    }


    // Check listing availability

    private void checkListingAvailable(
            MaterialListing listing) {

        if (listing.getStatus() != ListingStatus.ACTIVE

                && listing.getStatus()
                        != ListingStatus.PARTIALLY_RESERVED) {

            throw conflict("Listing is not available");
        }
    }


    // Validate quantity

    private void checkQuantity(
            BigDecimal quantity,
            BigDecimal available) {

        if (quantity == null || quantity.signum() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero");
        }

        if (quantity.compareTo(available) > 0) {

            throw conflict(
                    "Requested quantity exceeds available inventory");
        }
    }


    // Convert offer to DTO

    private OfferResponse toOfferResponse(
            OfferHistory offer) {

        return new OfferResponse(
                offer.getId(),
                offer.getRequestId(),
                offer.getOfferedByUserId(),
                offer.getOfferedQty(),
                offer.getTerms(),
                offer.getResponseStatus(),
                offer.getOfferVersion(),
                offer.getCreatedAt());
    }


    // Convert request to DTO

    private RequestResponse toResponse(
            ExchangeRequest r) {

        MaterialListing listing = r.getListing();

        User buyer = r.getBuyer();

        User supplier = listing.getSupplier();


        OfferResponse latestOffer = offers
                .findTopByRequestIdOrderByOfferVersionDesc(
                        r.getId())
                .map(this::toOfferResponse)
                .orElse(null);


        Long exchangeId = exchanges
                .findByRequestId(r.getId())
                .map(Exchange::getId)
                .orElse(null);


        return new RequestResponse(
                r.getId(),
                listing.getId(),
                listing.getTitle(),
                buyer.getId(),
                buyer.getName(),
                supplier.getId(),
                supplier.getName(),
                r.getRequestedQty(),
                r.getStatus(),
                latestOffer,
                exchangeId,
                r.getCreatedAt(),
                r.getUpdatedAt());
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