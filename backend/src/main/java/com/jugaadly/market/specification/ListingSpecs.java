package com.jugaadly.market.specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;

import com.jugaadly.market.dto.ListingSearch;
import com.jugaadly.market.entity.MaterialListing;
import com.jugaadly.market.enums.ListingStatus;

public final class ListingSpecs {

    public static Specification<MaterialListing> from(
            ListingSearch q) {

        return (root, query, cb) -> {

            List<Predicate> p = new ArrayList<>();

            p.add(root.get("status").in(
                    ListingStatus.ACTIVE,
                    ListingStatus.PARTIALLY_RESERVED));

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

            return cb.and(p.toArray(new Predicate[0]));
        };
    }
}