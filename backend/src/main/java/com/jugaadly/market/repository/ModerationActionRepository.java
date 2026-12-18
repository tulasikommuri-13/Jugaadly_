package com.jugaadly.market.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jugaadly.market.entity.ModerationAction;

public interface ModerationActionRepository
        extends JpaRepository<ModerationAction, Long> {

    List<ModerationAction> findByListingIdOrderByCreatedAtDesc(
            Long listingId);

    List<ModerationAction> findByFlagIdOrderByCreatedAtDesc(
            Long flagId);
}
