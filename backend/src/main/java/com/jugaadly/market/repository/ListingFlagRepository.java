package com.jugaadly.market.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jugaadly.market.entity.ListingFlag;
import com.jugaadly.market.enums.FlagStatus;

public interface ListingFlagRepository
        extends JpaRepository<ListingFlag, Long> {

    boolean existsByListingIdAndReporterIdAndStatusIn(
            Long listingId,
            Long reporterId,
            Collection<FlagStatus> statuses);

    List<ListingFlag> findByStatusOrderByCreatedAtDesc(
            FlagStatus status);

    List<ListingFlag> findAllByOrderByCreatedAtDesc();

    List<ListingFlag> findByListingIdOrderByCreatedAtDesc(
            Long listingId);

    List<ListingFlag> findByReporterIdOrderByCreatedAtDesc(Long reporterId);

    long countByStatusIn(Collection<FlagStatus> statuses);

    long countByStatus(FlagStatus status);
}
