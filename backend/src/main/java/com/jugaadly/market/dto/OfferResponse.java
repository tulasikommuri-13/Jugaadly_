package com.jugaadly.market.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.jugaadly.market.enums.OfferStatus;

public record OfferResponse(

    Long id,
    Long requestId,
    Long offeredByUserId,
    BigDecimal offeredQty,
    BigDecimal offeredUnitPrice,
    BigDecimal totalAmount,
    String terms,
    OfferStatus responseStatus,
    Integer offerVersion,
    LocalDateTime createdAt

) {}
