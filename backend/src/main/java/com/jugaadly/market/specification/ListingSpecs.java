package com.jugaadly.market.specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.time.LocalDate;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;

import com.jugaadly.market.dto.ListingSearch;
import com.jugaadly.market.entity.MaterialListing;
import com.jugaadly.market.enums.ListingStatus;

public final class ListingSpecs {

    public static Specification<MaterialListing> from(
            ListingSearch q) {

        return from(q, false);
    }

    public static Specification<MaterialListing> from(
            ListingSearch q, boolean nearby) {

        return (root, query, cb) -> {

            List<Predicate> p = new ArrayList<>();

            p.add(root.get("status").in(
                    ListingStatus.ACTIVE,
                    ListingStatus.PARTIALLY_RESERVED));

            LocalDate today = LocalDate.now();
            p.add(cb.or(cb.isNull(root.get("availableFrom")),
                    cb.lessThanOrEqualTo(root.get("availableFrom"), today)));
            p.add(cb.or(cb.isNull(root.get("availableUntil")),
                    cb.greaterThanOrEqualTo(root.get("availableUntil"), today)));

            if (nearby) {
                p.add(cb.isNotNull(root.get("latitude")));
                p.add(cb.isNotNull(root.get("longitude")));
                if (query != null && query.getResultType() != Long.class) {
                    var latitude = cb.function("radians", Double.class, root.get("latitude"));
                    var longitude = cb.function("radians", Double.class, root.get("longitude"));
                    double originLatRadians = Math.toRadians(q.originLatitude().doubleValue());
                    double originLonRadians = Math.toRadians(q.originLongitude().doubleValue());
                    var latDelta = cb.diff(latitude, cb.literal(originLatRadians));
                    var lonDelta = cb.diff(longitude, cb.literal(originLonRadians));
                    var sinLat = cb.function("sin", Double.class, cb.quot(latDelta, cb.literal(2.0)));
                    var sinLon = cb.function("sin", Double.class, cb.quot(lonDelta, cb.literal(2.0)));
                    var termOne = cb.prod(sinLat, sinLat);
                    var termTwo = cb.prod(
                            cb.prod(cb.function("cos", Double.class, latitude), cb.literal(Math.cos(originLatRadians))),
                            cb.prod(sinLon, sinLon));
                    var haversine = cb.sum(termOne, termTwo);
                    var angle = cb.prod(cb.literal(2.0),
                            cb.function("asin", Double.class,
                                    cb.function("sqrt", Double.class, haversine)));
                    var distanceKm = cb.prod(cb.literal(6371.0088), angle);
                    query.orderBy(cb.asc(distanceKm), cb.asc(root.get("id")));
                }
            }

            if (q.keyword() != null &&
                    !q.keyword().isBlank()) {

                String like = "%" +
                        q.keyword().trim()
                        .toLowerCase(Locale.ROOT) + "%";

                p.add(cb.or(
                        cb.like(cb.lower(root.get("title")), like),
                        cb.like(cb.lower(root.get("description")), like)
                ));
            }

            if (q.subcategoryId() != null) {

                p.add(cb.equal(
                        root.get("subcategory").get("id"),
                        q.subcategoryId()));
            }

            if (q.categoryId() != null) {

                p.add(cb.equal(
                        root.get("subcategory")
                            .get("category").get("id"),
                        q.categoryId()));
            }

            if (q.condition() != null) {

                p.add(cb.equal(
                        root.get("conditionGrade"),
                        q.condition()));
            }

            if (q.location() != null &&
                    !q.location().isBlank()) {

                p.add(cb.like(
                        cb.lower(root.get("location")),
                        "%" + q.location().trim()
                        .toLowerCase(Locale.ROOT) + "%"));
            }

            if (q.minQuantity() != null) {
                p.add(cb.greaterThanOrEqualTo(root.get("quantityTotal"), q.minQuantity()));
            }
            if (q.maxQuantity() != null) {
                p.add(cb.lessThanOrEqualTo(root.get("quantityTotal"), q.maxQuantity()));
            }
            if (q.unit() != null) {
                p.add(cb.equal(root.get("unit"), q.unit()));
            }
            if (q.minPrice() != null) {
                p.add(cb.greaterThanOrEqualTo(root.get("pricePerUnit"), q.minPrice()));
            }
            if (q.maxPrice() != null) {
                p.add(cb.lessThanOrEqualTo(root.get("pricePerUnit"), q.maxPrice()));
            }

            return cb.and(p.toArray(new Predicate[0]));
        };
    }
}
