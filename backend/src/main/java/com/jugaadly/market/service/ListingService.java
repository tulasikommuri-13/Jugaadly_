package com.jugaadly.market.service;

import org.springframework.stereotype.Service;
import java.time.LocalDate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.jugaadly.market.entity.*;
import com.jugaadly.market.dto.*;
import com.jugaadly.market.enums.ListingStatus;
import com.jugaadly.market.repository.*;
import com.jugaadly.market.specification.ListingSpecs;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ListingService {

    private final MaterialListingRepository listings;
    private final SubcategoryRepository subcategories;
    private final UserRepository users;
    private final InventoryService inventory;
    private final ReviewRepository reviews;

    @Transactional
    public ListingResponse create(
            Long userId, ListingRequest r) {

        Subcategory sub = validSubcategory(r.subcategoryId());

        validateDates(r);

        MaterialListing l = new MaterialListing();

        l.setSupplier(users.getReferenceById(userId));

        apply(l, r, sub);

        l.setStatus(ListingStatus.ACTIVE);

        return toResponse(listings.save(l));
    }

    @Transactional
    public ListingResponse update(
            Long id, Long userId, ListingRequest r) {

        MaterialListing l = ownedBy(id, userId);

        Stock s = inventory.stockOf(l);

        if (r.quantityTotal().compareTo(
                s.reserved().add(s.exchanged())) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Quantity cannot be lower than reserved + exchanged");
        }

        Subcategory sub = validSubcategory(r.subcategoryId());

        validateDates(r);

        apply(l, r, sub);

        Stock updated = inventory.stockOf(l);

        if (l.getStatus() == ListingStatus.ACTIVE ||
            l.getStatus() == ListingStatus.PARTIALLY_RESERVED ||
            l.getStatus() == ListingStatus.UNAVAILABLE) {

            if (updated.available().signum() == 0) {
                l.setStatus(ListingStatus.UNAVAILABLE);
            } else if (updated.reserved().signum() > 0) {
                l.setStatus(ListingStatus.PARTIALLY_RESERVED);
            } else {
                l.setStatus(ListingStatus.ACTIVE);
            }
        }

        return toResponse(l);
    }

    @Transactional
    public void deactivate(Long id, Long userId) {

        MaterialListing l = ownedBy(id, userId);

        if (inventory.stockOf(l).reserved().signum() > 0) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Listing has reserved materials");
        }

        l.setStatus(ListingStatus.DEACTIVATED);
    }

    @Transactional(readOnly = true)
    public ListingResponse get(Long id) {

        MaterialListing l = listings.findById(id)

                .filter(x ->
                        x.getStatus() != ListingStatus.DEACTIVATED &&
                        x.getStatus() != ListingStatus.DRAFT &&
                        x.getStatus() != ListingStatus.FLAGGED)

                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Listing not found"));

        return toResponse(l);
    }

    @Transactional(readOnly = true)
    public Page<ListingResponse> search(
            ListingSearch q, Pageable pageable) {
        boolean nearby = pageable.getSort().stream()
                .anyMatch(order -> order.getProperty().equalsIgnoreCase("distance"));
        if (nearby) {
            if (q.originLatitude() == null || q.originLongitude() == null
                    || q.originLatitude().abs().compareTo(java.math.BigDecimal.valueOf(90)) > 0
                    || q.originLongitude().abs().compareTo(java.math.BigDecimal.valueOf(180)) > 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Valid origin coordinates are required for nearby sorting");
            }
            pageable = org.springframework.data.domain.PageRequest.of(
                    pageable.getPageNumber(), pageable.getPageSize());
        }

        boolean comparePrice = pageable.getSort().stream()
                .anyMatch(order -> order.getProperty().equals("pricePerUnit"));
        if ((comparePrice && (q.subcategoryId() == null || q.unit() == null))
                || ((q.minPrice() != null || q.maxPrice() != null) && q.unit() == null)
                || ((q.minQuantity() != null || q.maxQuantity() != null) && q.unit() == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Price and quantity comparisons require a unit; lowest-price sorting also requires a subcategory");
        }
        if ((q.minPrice() != null && q.minPrice().signum() < 0)
                || (q.maxPrice() != null && q.maxPrice().signum() < 0)
                || (q.minQuantity() != null && q.minQuantity().signum() < 0)
                || (q.maxQuantity() != null && q.maxQuantity().signum() < 0)
                || (q.minPrice() != null && q.maxPrice() != null && q.minPrice().compareTo(q.maxPrice()) > 0)
                || (q.minQuantity() != null && q.maxQuantity() != null && q.minQuantity().compareTo(q.maxQuantity()) > 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Filter ranges must be non-negative and minimum values cannot exceed maximum values");
        }

        if (pageable.getSort().isUnsorted()) {
            pageable = org.springframework.data.domain.PageRequest.of(
                    pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by(Sort.Direction.DESC, "createdAt"));
        }

        return listings.findAll(
                ListingSpecs.from(q, nearby), pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ListingResponse> mine(
            Long userId, Pageable pageable) {

        return listings.findBySupplierId(userId, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ListingResponse> adminAll(Pageable pageable) {
        return listings.findAll(pageable).map(this::toResponse);
    }

    private MaterialListing ownedBy(
            Long id, Long userId) {

        MaterialListing l = listings.findByIdForUpdate(id)

                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Listing not found"));

        if (!l.getSupplier().getId().equals(userId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Not your listing");
        }

        return l;
    }

    private Subcategory validSubcategory(Long id) {

        Subcategory sub = subcategories.findById(id)

                .filter(Subcategory::getActive)

                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid subcategory"));

        if (!sub.getCategory().getActive() ||
                sub.getCategory().getProhibited()) {

            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Category not allowed");
        }

        return sub;
    }

    private void validateDates(ListingRequest r) {

        if (r.availableFrom() != null &&
                r.availableUntil() != null &&
                r.availableUntil().isBefore(r.availableFrom())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "availableUntil is before availableFrom");
        }
        if (r.availableUntil() != null &&
                r.availableUntil().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "availableUntil cannot be in the past");
        }
    }

    private void apply(
            MaterialListing l,
            ListingRequest r,
            Subcategory sub) {

        l.setSubcategory(sub);
        l.setTitle(r.title().trim());
        l.setDescription(r.description());
        l.setComposition(r.composition());
        l.setDimensions(r.dimensions());
        l.setQuantityTotal(r.quantityTotal());
        l.setPricePerUnit(r.pricePerUnit());
        l.setUnit(r.unit());
        l.setConditionGrade(r.conditionGrade());
        l.setLocation(r.location());
        l.setLatitude(r.latitude());
        l.setLongitude(r.longitude());
        l.setAvailableFrom(r.availableFrom());
        l.setAvailableUntil(r.availableUntil());
        l.setPickupDetails(r.pickupDetails());
    }

    public ListingResponse toResponse(MaterialListing l) {

        Stock s = inventory.stockOf(l);

        Subcategory sub = l.getSubcategory();
        SupplierReviewStats rating = reviews.supplierStats(l.getSupplier().getId());

        return new ListingResponse(

                l.getId(),
                l.getSupplier().getId(),
                l.getSupplier().getName(),
                rating.averageRating(),
                rating.reviewCount(),

                sub.getCategory().getId(),
                sub.getId(),
                sub.getCategory().getName(),
                sub.getName(),

                l.getTitle(),
                l.getDescription(),
                l.getComposition(),
                l.getDimensions(),

                s.total(),
                s.available(),
                s.reserved(),
                s.exchanged(),

                l.getPricePerUnit(),

                l.getUnit(),
                l.getConditionGrade(),

                l.getLocation(),

                l.getLatitude(),

                l.getLongitude(),

                l.getAvailableFrom(),
                l.getAvailableUntil(),

                l.getPickupDetails(),
                l.getStatus(),
                l.getCreatedAt()
        );
    }
}
