package com.jugaadly.market.dto;

import java.math.BigDecimal;

import com.jugaadly.market.enums.ResolutionType;

import jakarta.validation.constraints.*;

public record ResolutionRequest(

        @NotNull
        ResolutionType resolutionType,

        @NotBlank
        @Size(max = 2000)
        String resolutionNotes,

        @DecimalMin("0.001")
        @Digits(integer = 9, fraction = 3)
        BigDecimal adjustedQty

) {}
