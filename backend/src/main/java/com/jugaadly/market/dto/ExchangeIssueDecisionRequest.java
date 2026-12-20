package com.jugaadly.market.dto;

import com.jugaadly.market.enums.IssueStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ExchangeIssueDecisionRequest(
        @NotNull IssueStatus status,
        @NotBlank @Size(max = 2000) String resolutionRemarks) {}
