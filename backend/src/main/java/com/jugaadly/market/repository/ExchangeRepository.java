package com.jugaadly.market.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import com.jugaadly.market.entity.Exchange;

public interface ExchangeRepository
        extends JpaRepository<Exchange, Long> {

    Optional<Exchange> findByRequestId(Long requestId);

    @Query("select e from Exchange e " +
           "where e.request.buyer.id = :userId " +
           "or e.request.listing.supplier.id = :userId " +
           "order by e.createdAt desc")
    List<Exchange> findMine(@Param("userId") Long userId);
}