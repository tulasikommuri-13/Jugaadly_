package com.jugaadly.market.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jugaadly.market.entity.OfferHistory;

public interface OfferHistoryRepository
        extends JpaRepository<OfferHistory, Long> {

    List<OfferHistory>
        findByRequestIdOrderByOfferVersionAsc(Long requestId);

    Optional<OfferHistory>
        findTopByRequestIdOrderByOfferVersionDesc(Long requestId);
}