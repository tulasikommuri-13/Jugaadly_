package com.jugaadly.market.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import com.jugaadly.market.entity.Exchange;
import com.jugaadly.market.enums.ExchangeStatus;

public interface ExchangeRepository
        extends JpaRepository<Exchange, Long> {

    Optional<Exchange> findByRequestId(Long requestId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Exchange e where e.id = :id")
    Optional<Exchange> findByIdForUpdate(@Param("id") Long id);

    long countByStatusIn(java.util.Collection<ExchangeStatus> statuses);

    @Query("select e from Exchange e " +
           "where e.request.buyer.id = :userId " +
           "or e.request.listing.supplier.id = :userId " +
           "order by e.createdAt desc")
    List<Exchange> findMine(@Param("userId") Long userId);
}
