package com.jugaadly.market.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.jugaadly.market.dto.*;
import com.jugaadly.market.entity.*;
import com.jugaadly.market.enums.*;
import com.jugaadly.market.repository.*;
import com.jugaadly.market.mapper.ExchangeMapper;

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


    // CREATE REQUEST

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public RequestResponse create(
            Long listingId,
            Long buyerId,
            CreateRequestDto dto) {

        MaterialListing l = listings.findByIdForUpdate(listingId)
                .orElseThrow(() -> notFound("Listing not found"));

        checkListingAvailable(l);

        validatePickup(l, dto.preferredPickupSlot());

        if (l.getPricePerUnit() == null || l.getPricePerUnit().signum() <= 0) {
            throw conflict("This listing does not have a valid unit price");
        }

        if (l.getSupplier().getId().equals(buyerId)) {

            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "You cannot request your own listing");
        }

        checkQuantity(dto.quantity(), l);

        ExchangeRequest r = new ExchangeRequest();

        r.setListing(l);
        r.setBuyer(users.getReferenceById(buyerId));
        r.setRequestedQty(dto.quantity());
        r.setQuotedUnitPrice(l.getPricePerUnit());
        r.setTotalAmount(total(dto.quantity(), l.getPricePerUnit()));
        r.setPreferredPickupSlot(dto.preferredPickupSlot());
        r.setBuyerMessage(dto.message() != null ? dto.message() : dto.terms());
        r.setStatus(RequestStatus.PENDING);

        requests.save(r);

        OfferHistory o = new OfferHistory();

        o.setRequestId(r.getId());
        o.setOfferedByUserId(buyerId);
        o.setOfferedQty(dto.quantity());
        o.setTerms(dto.message() != null ? dto.message() : dto.terms());
        o.setOfferedUnitPrice(l.getPricePerUnit());
        o.setOfferVersion(1);
        o.setResponseStatus(OfferStatus.PENDING);

        offers.save(o);

        notifications.create(l.getSupplier().getId(),
                "New purchase request",
                dto.quantity() + " " + l.getUnit() + " of " + l.getTitle()
                        + " was requested.",
                "REQUEST_CREATED", r.getId());

        return toResponse(r);
    }


    // BUYER REQUESTS

    @Transactional(readOnly = true)
    public List<RequestResponse> mine(Long buyerId) {

        return requests
                .findByBuyerIdOrderByCreatedAtDesc(buyerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }


    // SUPPLIER REQUESTS

    @Transactional(readOnly = true)
    public List<RequestResponse> incoming(Long supplierId) {

        return requests
                .findByListingSupplierIdOrderByCreatedAtDesc(
                        supplierId)
                .stream()
                .map(this::toResponse)
                .toList();
    }


    // OFFER HISTORY

    @Transactional(readOnly = true)
    public List<OfferResponse> history(
            Long requestId, Long userId) {

        ExchangeRequest r = requests.findById(requestId)
                .orElseThrow(() -> notFound("Request not found"));

        checkParticipant(r, userId);

        return offers
                .findByRequestIdOrderByOfferVersionAsc(requestId)
                .stream()
                .map(this::toOfferResponse)
                .toList();
    }


    // COUNTER OFFER

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public OfferResponse counter(
            Long requestId,
            Long userId,
            CounterOfferDto dto) {

        ExchangeRequest r = requests
                .findByIdForUpdate(requestId)
                .orElseThrow(() -> notFound("Request not found"));

        checkParticipant(r, userId);
        checkOpen(r);

        OfferHistory current = offers
                .findTopByRequestIdOrderByOfferVersionDesc(
                        requestId)
                .orElseThrow(() -> notFound("Offer not found"));

        if (current.getResponseStatus() != OfferStatus.PENDING) {

            throw conflict("Offer is no longer pending");
        }

        if (current.getOfferedByUserId().equals(userId)) {

            throw conflict("Wait for the other party to respond");
        }

        MaterialListing l = listings
                .findByIdForUpdate(r.getListing().getId())
                .orElseThrow(() -> notFound("Listing not found"));

        checkListingAvailable(l);
        checkQuantity(dto.quantity(), l);

        current.setResponseStatus(OfferStatus.SUPERSEDED);

        OfferHistory next = new OfferHistory();

        next.setRequestId(requestId);
        next.setOfferedByUserId(userId);
        next.setOfferedQty(dto.quantity());
        next.setTerms(dto.terms());
        next.setOfferedUnitPrice(dto.unitPrice());
        next.setOfferVersion(current.getOfferVersion() + 1);
        next.setResponseStatus(OfferStatus.PENDING);

        offers.save(next);

        r.setStatus(RequestStatus.COUNTERED);

        notifications.create(current.getOfferedByUserId(),
                "Counteroffer received",
                "A counteroffer was made for " + r.getListing().getTitle() + ".",
                "COUNTEROFFER_RECEIVED", r.getId());

        return toOfferResponse(next);
    }


    // ACCEPT OFFER - CRITICAL TRANSACTION

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ExchangeResponse acceptOffer(
            Long requestId,
            Long offerId,
            Long userId) {

        // Always lock request first

        ExchangeRequest r = requests
                .findByIdForUpdate(requestId)
                .orElseThrow(() -> notFound("Request not found"));

        checkParticipant(r, userId);
        checkOpen(r);

        // Lock listing second

        MaterialListing l = listings
                .findByIdForUpdate(r.getListing().getId())
                .orElseThrow(() -> notFound("Listing not found"));

        OfferHistory offer = validOffer(
                requestId, offerId, userId);

        checkListingAvailable(l);

        Stock stock = inventory.stockOf(l);

        if (offer.getOfferedQty().signum() <= 0 ||
                offer.getOfferedQty().compareTo(
                        stock.available()) > 0) {

            throw conflict("Not enough quantity available");
        }

        if (exchanges.findByRequestId(requestId).isPresent()) {

            throw conflict("Exchange already exists");
        }

        // Accept request and offer

        offer.setResponseStatus(OfferStatus.ACCEPTED);
        r.setStatus(RequestStatus.ACCEPTED);

        BigDecimal agreedUnitPrice = offer.getOfferedUnitPrice() != null
                ? offer.getOfferedUnitPrice() : r.getListing().getPricePerUnit();
        if (agreedUnitPrice == null || agreedUnitPrice.signum() <= 0) {
            throw conflict("This request has no valid unit price");
        }

        // Create exchange

        Exchange ex = new Exchange();

        ex.setRequest(r);
        ex.setAgreedQty(offer.getOfferedQty());
        ex.setAgreedUnitPrice(agreedUnitPrice);
        ex.setTotalAmount(total(offer.getOfferedQty(), agreedUnitPrice));
        ex.setPickupSlot(r.getPreferredPickupSlot());
        ex.setCollectionLocation(l.getLocation());
        ex.setStatus(ExchangeStatus.SCHEDULE_PENDING);

        exchanges.save(ex);

        // Reserve inventory

        movements.save(InventoryMovement.of(

                l.getId(),
                ex.getId(),
                MovementType.RESERVE,
                offer.getOfferedQty()
        ));

        BigDecimal availableAfter = stock.available()
                .subtract(offer.getOfferedQty());

        if (availableAfter.signum() == 0) {

            l.setStatus(ListingStatus.UNAVAILABLE);

        } else {

            l.setStatus(ListingStatus.PARTIALLY_RESERVED);
        }

        notifications.create(r.getBuyer().getId(), "Request accepted",
                "Your request for " + l.getTitle() + " was accepted.",
                "REQUEST_ACCEPTED", r.getId());

        return exchangeMapper.toResponse(ex, null, null);
    }


    // REJECT OFFER

    @Transactional
    public RequestResponse rejectOffer(
            Long requestId,
            Long offerId,
            Long userId) {

        ExchangeRequest r = requests
                .findByIdForUpdate(requestId)
                .orElseThrow(() -> notFound("Request not found"));

        checkParticipant(r, userId);
        checkOpen(r);

        OfferHistory offer = validOffer(
                requestId, offerId, userId);

        offer.setResponseStatus(OfferStatus.REJECTED);
        r.setStatus(RequestStatus.REJECTED);

        notifications.create(offer.getOfferedByUserId(), "Request declined",
                "Your offer for " + r.getListing().getTitle() + " was declined.",
                "REQUEST_REJECTED", r.getId());

        return toResponse(r);
    }


    // VALIDATE OFFER

    private OfferHistory validOffer(
            Long requestId,
            Long offerId,
            Long userId) {

        OfferHistory offer = offers.findById(offerId)

                .filter(o ->
                        o.getRequestId().equals(requestId))

                .orElseThrow(() -> notFound("Offer not found"));

        if (offer.getResponseStatus() != OfferStatus.PENDING) {

            throw conflict("Offer is no longer pending");
        }

        if (offer.getOfferedByUserId().equals(userId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot respond to your own offer");
        }

        return offer;
    }


    // VALIDATE PARTICIPANT

    private void checkParticipant(
            ExchangeRequest r, Long userId) {

        if (!r.isParticipant(userId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not a participant");
        }
    }


    // VALIDATE REQUEST STATUS

    private void checkOpen(ExchangeRequest r) {

        if (r.getStatus() != RequestStatus.PENDING &&
                r.getStatus() != RequestStatus.COUNTERED) {

            throw conflict("Request is no longer open");
        }
    }


    // VALIDATE LISTING STATUS

    private void checkListingAvailable(MaterialListing l) {

        if (l.getStatus() != ListingStatus.ACTIVE &&
                l.getStatus() != ListingStatus.PARTIALLY_RESERVED) {

            throw conflict("Listing is not available");
        }

        LocalDate today = LocalDate.now();
        if ((l.getAvailableFrom() != null && today.isBefore(l.getAvailableFrom()))
                || (l.getAvailableUntil() != null && today.isAfter(l.getAvailableUntil()))) {
            throw conflict("Listing is not currently available");
        }
    }


    // VALIDATE QUANTITY

    private void checkQuantity(
            BigDecimal quantity, MaterialListing l) {

        if (quantity == null || quantity.signum() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be positive");
        }

        if (quantity.compareTo(
                inventory.stockOf(l).available()) > 0) {

            throw conflict("Quantity exceeds available stock");
        }
    }


    // ERROR HELPERS

    private ResponseStatusException notFound(String message) {

        return new ResponseStatusException(
                HttpStatus.NOT_FOUND, message);
    }

    private ResponseStatusException conflict(String message) {

        return new ResponseStatusException(
                HttpStatus.CONFLICT, message);
    }

    private BigDecimal total(BigDecimal quantity, BigDecimal unitPrice) {
        return quantity.multiply(unitPrice).setScale(2, RoundingMode.HALF_UP);
    }

    private void validatePickup(MaterialListing listing, LocalDateTime pickup) {
        if (pickup == null || !pickup.isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Preferred pickup must be in the future");
        }
        LocalDate day = pickup.toLocalDate();
        if (listing.getAvailableFrom() != null && day.isBefore(listing.getAvailableFrom())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Pickup is before this listing becomes available");
        }
        if (listing.getAvailableUntil() != null && day.isAfter(listing.getAvailableUntil())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Pickup is after this listing's availability period");
        }
    }


    // CONVERT OFFER TO DTO

    private OfferResponse toOfferResponse(OfferHistory o) {

        return new OfferResponse(

                o.getId(),
                o.getRequestId(),
                o.getOfferedByUserId(),
                o.getOfferedQty(),
                o.getOfferedUnitPrice(),
                o.getOfferedUnitPrice() == null ? null
                        : total(o.getOfferedQty(), o.getOfferedUnitPrice()),
                o.getTerms(),
                o.getResponseStatus(),
                o.getOfferVersion(),
                o.getCreatedAt()
        );
    }


    // CONVERT REQUEST TO DTO

    private RequestResponse toResponse(ExchangeRequest r) {

        MaterialListing l = r.getListing();

        OfferResponse latest = offers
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
                l.getId(),
                l.getTitle(),

                r.getBuyer().getId(),
                r.getBuyer().getName(),

                l.getSupplier().getId(),
                l.getSupplier().getName(),

                r.getRequestedQty(),
                r.getQuotedUnitPrice(),
                r.getTotalAmount(),
                r.getPreferredPickupSlot(),
                r.getBuyerMessage(),
                r.getStatus(),

                latest,
                exchangeId,

                r.getCreatedAt(),
                r.getUpdatedAt()
        );
    }
}
