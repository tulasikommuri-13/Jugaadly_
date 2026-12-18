package com.jugaadly.market.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jugaadly.market.entity.ListingImage;

public interface ListingImageRepository
        extends JpaRepository<ListingImage, Long> {

    List<ListingImage> findByListingIdOrderByIdAsc(Long listingId);

    java.util.Optional<ListingImage> findByIdAndListingId(
            Long id, Long listingId);
}
