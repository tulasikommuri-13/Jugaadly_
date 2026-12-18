package com.jugaadly.market.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import com.jugaadly.market.entity.ExchangeRequest;

public interface ExchangeRequestRepository
        extends JpaRepository<ExchangeRequest, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from ExchangeRequest r where r.id = :id")
    Optional<ExchangeRequest> findByIdForUpdate(
            @Param("id") Long id);

    List<ExchangeRequest> findByBuyerIdOrderByCreatedAtDesc(
            Long buyerId);

    List<ExchangeRequest>
        findByListingSupplierIdOrderByCreatedAtDesc(
                Long supplierId);
}