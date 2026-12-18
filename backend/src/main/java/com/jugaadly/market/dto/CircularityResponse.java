package com.jugaadly.market.dto;

import java.math.BigDecimal;

import com.jugaadly.market.enums.Unit;

public record CircularityResponse(

        Unit unit,

        BigDecimal listedQuantity,

        BigDecimal requestedQuantity,

        BigDecimal reservedQuantity,

        BigDecimal exchangedQuantity,

        BigDecimal verifiedQuantity

) {}
