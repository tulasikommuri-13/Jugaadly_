package com.jugaadly.market.dto;

import java.time.LocalDateTime;
import com.jugaadly.market.enums.ExchangeIssueType;
import com.jugaadly.market.enums.IssueStatus;

public record ExchangeIssueResponse(
        Long id, Long exchangeId, Long reporterId, String reporterName,
        Long buyerId, String buyerName, Long supplierId, String supplierName,
        Long listingId, String listingTitle, ExchangeIssueType issueType,
        String description, boolean hasEvidence, IssueStatus status,
        Long reviewedByAdminId, String resolutionRemarks,
        LocalDateTime createdAt, LocalDateTime resolvedAt) {}
