package com.jugaadly.market.dto;

import java.time.LocalDateTime;
import com.jugaadly.market.enums.FlagStatus;

public record FlagResponse(
        Long id, Long listingId, String listingTitle, Long supplierId,
        String supplierName, Long reporterId, String reporterName,
        String reason, String details, FlagStatus status,
        boolean hasEvidence, LocalDateTime createdAt, LocalDateTime reviewedAt,
        Long reviewedByAdminId, String resolutionRemarks) {}
