package com.jugaadly.market.dto;

import java.math.BigDecimal;

public record Stock(
    BigDecimal total,
    BigDecimal available,
    BigDecimal reserved,
    BigDecimal exchanged
) {}