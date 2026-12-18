package com.jugaadly.market.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jugaadly.market.entity.DisputeResolution;

public interface DisputeResolutionRepository
        extends JpaRepository<DisputeResolution, Long> {

    List<DisputeResolution> findByExchangeIdOrderByCreatedAtDesc(
            Long exchangeId);
}
