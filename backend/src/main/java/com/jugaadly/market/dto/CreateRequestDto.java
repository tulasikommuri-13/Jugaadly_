package com.jugaadly.market.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.validation.constraints.*;

public record CreateRequestDto(

    @NotNull
    @DecimalMin("0.001")
    @Digits(integer = 9, fraction = 3)
    BigDecimal quantity,

    @NotNull
    @Future
    LocalDateTime preferredPickupSlot,

    @Size(max = 5000)
    String message,

    // Kept for existing API clients while they migrate to message.
    String terms

) {}
