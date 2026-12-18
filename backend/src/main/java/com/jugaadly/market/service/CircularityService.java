package com.jugaadly.market.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.jugaadly.market.dto.CircularityResponse;
import com.jugaadly.market.entity.Exchange;
import com.jugaadly.market.entity.ExchangeRequest;
import com.jugaadly.market.entity.InventoryMovement;
import com.jugaadly.market.entity.MaterialListing;
import com.jugaadly.market.enums.ExchangeStatus;
import com.jugaadly.market.enums.Unit;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CircularityService {

    private final EntityManager entityManager;

    private static class Totals {

        BigDecimal listed = BigDecimal.ZERO;
        BigDecimal requested = BigDecimal.ZERO;
        BigDecimal reserved = BigDecimal.ZERO;
        BigDecimal exchanged = BigDecimal.ZERO;
        BigDecimal verified = BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public List<CircularityResponse> report(
            Long categoryId,
            LocalDate from,
            LocalDate to) {

        if (from != null && to != null && from.isAfter(to)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "From date cannot be after to date");
        }

        LocalDateTime start =
                from == null
                ? null
                : from.atStartOfDay();

        LocalDateTime end =
                to == null
                ? null
                : to.plusDays(1).atStartOfDay();

        Map<Unit, Totals> totals =
                new EnumMap<>(Unit.class);

        List<MaterialListing> listings =
                entityManager.createQuery(
                        "select l from MaterialListing l",
                        MaterialListing.class)
                        .getResultList();

        for (MaterialListing listing : listings) {

            if (!matchesCategory(listing, categoryId)) {
                continue;
            }

            if (inRange(listing.getCreatedAt(), start, end)) {

                Totals t = totals.computeIfAbsent(
                        listing.getUnit(),
                        key -> new Totals());

                t.listed = t.listed.add(
                        listing.getQuantityTotal());
            }
        }

        List<ExchangeRequest> requests =
                entityManager.createQuery(
                        "select r from ExchangeRequest r",
                        ExchangeRequest.class)
                        .getResultList();

        for (ExchangeRequest request : requests) {

            MaterialListing listing = request.getListing();

            if (!matchesCategory(listing, categoryId)) {
                continue;
            }

            if (inRange(request.getCreatedAt(), start, end)) {

                Totals t = totals.computeIfAbsent(
                        listing.getUnit(),
                        key -> new Totals());

                t.requested = t.requested.add(
                        request.getRequestedQty());
            }
        }

        List<InventoryMovement> movements =
                entityManager.createQuery(
                        "select m from InventoryMovement m",
                        InventoryMovement.class)
                        .getResultList();

        for (InventoryMovement movement : movements) {

            MaterialListing listing =
                    entityManager.find(
                            MaterialListing.class,
                            movement.getListingId());

            if (listing == null
                    || !matchesCategory(listing, categoryId)) {

                continue;
            }

            boolean withinPeriod = inRange(
                    movement.getCreatedAt(),
                    start,
                    end);

            boolean beforeEnd =
                    end == null
                    || movement.getCreatedAt().isBefore(end);

            if (!beforeEnd) {
                continue;
            }

            Totals t = totals.computeIfAbsent(
                    listing.getUnit(),
                    key -> new Totals());

            BigDecimal quantity = movement.getQuantity();

            switch (movement.getType()) {

                case RESERVE -> {

                    t.reserved =
                            t.reserved.add(quantity);
                }

                case RELEASE -> {

                    t.reserved =
                            t.reserved.subtract(quantity);
                }

                case COMPLETE -> {

                    t.reserved =
                            t.reserved.subtract(quantity);

                    if (withinPeriod) {

                        t.exchanged =
                                t.exchanged.add(quantity);

                        if (movement.getExchangeId() != null) {

                            Exchange exchange =
                                    entityManager.find(
                                            Exchange.class,
                                            movement.getExchangeId());

                            if (exchange != null
                                    && exchange.getStatus()
                                    == ExchangeStatus.COMPLETED) {

                                t.verified =
                                        t.verified.add(quantity);
                            }
                        }
                    }
                }
            }
        }

        List<CircularityResponse> result =
                new ArrayList<>();

        totals.forEach((unit, t) -> {

            result.add(new CircularityResponse(
                    unit,
                    t.listed,
                    t.requested,
                    t.reserved,
                    t.exchanged,
                    t.verified));
        });

        return result;
    }

    private boolean matchesCategory(
            MaterialListing listing,
            Long categoryId) {

        if (categoryId == null) {
            return true;
        }

        return listing.getSubcategory() != null
                && listing.getSubcategory().getCategory() != null
                && categoryId.equals(
                        listing.getSubcategory()
                               .getCategory()
                               .getId());
    }

    private boolean inRange(
            LocalDateTime value,
            LocalDateTime start,
            LocalDateTime end) {

        if (value == null) {
            return false;
        }

        return (start == null || !value.isBefore(start))
                && (end == null || value.isBefore(end));
    }
}
