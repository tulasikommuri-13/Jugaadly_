package com.jugaadly.market.dto;

import com.jugaadly.market.enums.ExchangeIssueType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateExchangeIssueRequest(
        @NotNull ExchangeIssueType issueType,
        @NotBlank @Size(max = 5000) String description) {}
