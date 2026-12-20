package com.jugaadly.market.dto;
import java.time.LocalDateTime;
public record ComplaintResponse(Long id, String ticketId, Long reporterId,
 Long reportedUserId, String reportedUserName, Long listingId, String listingTitle,
 Long exchangeId, String reason, String description, boolean hasEvidence,
 String status, Long adminId, String adminReason, String resolutionRemarks,
 LocalDateTime createdAt, LocalDateTime updatedAt, LocalDateTime resolvedAt) {}
