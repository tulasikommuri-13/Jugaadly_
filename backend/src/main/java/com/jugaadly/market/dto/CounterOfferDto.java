package com.jugaadly.market.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public record CounterOfferDto(

    @NotNull
    @DecimalMin("0.001")
    @Digits(integer = 9, fraction = 3)
    BigDecimal quantity,

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 10, fraction = 2)
    BigDecimal unitPrice,

    String terms

) {}
