package com.jugaadly.market.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.jugaadly.market.entity.Review;
import com.jugaadly.market.dto.SupplierReviewStats;

public interface ReviewRepository extends JpaRepository<Review,Long> {
    List<Review> findByReviewerIdOrRevieweeIdOrderByCreatedAtDesc(Long reviewerId, Long revieweeId);
    boolean existsByExchangeIdAndReviewerId(Long exchangeId, Long reviewerId);

    List<Review> findByRevieweeIdOrderByCreatedAtDesc(Long revieweeId);

    @Query("select new com.jugaadly.market.dto.SupplierReviewStats(" +
            "avg(r.rating), count(r)) from Review r where r.revieweeId = :supplierId")
    SupplierReviewStats supplierStats(@Param("supplierId") Long supplierId);
}
