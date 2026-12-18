package com.jugaadly.market.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Size;

public record HandoverRequest(

    @NotNull
    @DecimalMin("0.001")
    @Digits(integer = 9, fraction = 3)
    BigDecimal actualQty,

    String notes,

    @Size(max = 2048)
    String proofUrl

) {}