package com.jugaadly.market.repository;

import java.math.BigDecimal;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import com.jugaadly.market.entity.InventoryMovement;
import com.jugaadly.market.enums.MovementType;

public interface InventoryMovementRepository
        extends JpaRepository<InventoryMovement, Long> {

    @Query("select coalesce(sum(m.quantity), 0) " +
           "from InventoryMovement m " +
           "where m.listingId = :listingId " +
           "and m.type = :type")
    BigDecimal sumByType(
            @Param("listingId") Long listingId,
            @Param("type") MovementType type);
}