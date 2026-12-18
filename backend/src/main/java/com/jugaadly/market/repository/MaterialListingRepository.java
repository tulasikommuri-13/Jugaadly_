package com.jugaadly.market.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import com.jugaadly.market.entity.MaterialListing;

public interface MaterialListingRepository
        extends JpaRepository<MaterialListing, Long>,
                JpaSpecificationExecutor<MaterialListing> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from MaterialListing l where l.id = :id")
    Optional<MaterialListing> findByIdForUpdate(
            @Param("id") Long id);

    Page<MaterialListing> findBySupplierId(
            Long supplierId,
            Pageable pageable);
}