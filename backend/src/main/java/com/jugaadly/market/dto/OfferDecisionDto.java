package com.jugaadly.market.dto;

import jakarta.validation.constraints.NotNull;

public record OfferDecisionDto(

    @NotNull
    Boolean accept

) {}