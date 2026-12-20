package com.jugaadly.market.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.jugaadly.market.dto.ReviewRequest;
import com.jugaadly.market.dto.ReviewResponse;
import com.jugaadly.market.entity.Exchange;
import com.jugaadly.market.entity.ExchangeRequest;
import com.jugaadly.market.entity.Review;
import com.jugaadly.market.enums.ExchangeStatus;
import com.jugaadly.market.repository.ExchangeRepository;
import com.jugaadly.market.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;

@Service @RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviews;
    private final ExchangeRepository exchanges;
    private final NotificationService notifications;

    @Transactional(readOnly=true)
    public List<ReviewResponse> mine(Long userId) {
        return reviews.findByReviewerIdOrRevieweeIdOrderByCreatedAtDesc(userId,userId)
                .stream().map(review->toResponse(review, exchanges.findById(review.getExchangeId()).orElse(null))).toList();
    }

    @Transactional
    public ReviewResponse create(Long exchangeId, Long reviewerId, ReviewRequest dto) {
        Exchange exchange=exchanges.findByIdForUpdate(exchangeId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Exchange not found"));
        if(exchange.getStatus()!=ExchangeStatus.COMPLETED)throw new ResponseStatusException(HttpStatus.CONFLICT,"Reviews are available only after an exchange is completed");
        ExchangeRequest request=exchange.getRequest();
        Long buyerId=request.getBuyer().getId();Long supplierId=request.getListing().getSupplier().getId();
        if(!buyerId.equals(reviewerId)&&!supplierId.equals(reviewerId))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only exchange participants can review");
        if(reviews.existsByExchangeIdAndReviewerId(exchangeId,reviewerId))throw new ResponseStatusException(HttpStatus.CONFLICT,"You have already reviewed this exchange");
        Long revieweeId=buyerId.equals(reviewerId)?supplierId:buyerId;
        Review review=new Review();review.setExchangeId(exchangeId);review.setReviewerId(reviewerId);review.setRevieweeId(revieweeId);review.setRating(dto.rating());review.setFeedback(dto.feedback());reviews.save(review);
        notifications.create(revieweeId,"New exchange review","A participant left a review for " + request.getListing().getTitle() + ".","REVIEW_RECEIVED",exchangeId);
        return toResponse(review,exchange);
    }

    @Transactional(readOnly=true)
    public List<ReviewResponse> forSupplier(Long supplierId) {
        return reviews.findByRevieweeIdOrderByCreatedAtDesc(supplierId)
                .stream().map(review -> toResponse(review,
                        exchanges.findById(review.getExchangeId()).orElse(null)))
                .toList();
    }

    private ReviewResponse toResponse(Review review, Exchange exchange) {
        String name=null;String title=null;
        if(exchange!=null){ExchangeRequest request=exchange.getRequest();title=request.getListing().getTitle();name=request.getBuyer().getId().equals(review.getRevieweeId())?request.getBuyer().getName():request.getListing().getSupplier().getName();}
        return new ReviewResponse(review.getId(),review.getExchangeId(),review.getReviewerId(),review.getRevieweeId(),name,title,review.getRating(),review.getFeedback(),review.getCreatedAt());
    }
}
