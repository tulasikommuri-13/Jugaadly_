package com.jugaadly.market.dto;
import jakarta.validation.constraints.*;
public record ComplaintRequest(Long listingId, Long exchangeId, Long reportedUserId,
 @NotBlank @Size(max=80) String reason, @NotBlank @Size(max=10000) String description) {}
