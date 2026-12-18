package com.jugaadly.market.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.jugaadly.market.entity.Review;

public interface ReviewRepository extends JpaRepository<Review,Long> {
    List<Review> findByReviewerIdOrRevieweeIdOrderByCreatedAtDesc(Long reviewerId, Long revieweeId);
    boolean existsByExchangeIdAndReviewerId(Long exchangeId, Long reviewerId);
}
