package com.jugaadly.market.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public record CounterOfferDto(

    @NotNull
    @DecimalMin("0.001")
    @Digits(integer = 9, fraction = 3)
    BigDecimal quantity,

    String terms

) {}