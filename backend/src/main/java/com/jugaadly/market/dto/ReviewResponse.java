package com.jugaadly.market.dto;

import java.time.LocalDateTime;

public record ReviewResponse(Long id, Long exchangeId, Long reviewerId,
        Long revieweeId, String revieweeName, String listingTitle,
        Integer rating, String feedback, LocalDateTime createdAt) {}
