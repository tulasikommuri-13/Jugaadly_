package com.jugaadly.market.dto;
import jakarta.validation.constraints.*;
public record ComplaintDecisionRequest(@NotBlank String action, String reason,
 String resolutionRemarks) {}
