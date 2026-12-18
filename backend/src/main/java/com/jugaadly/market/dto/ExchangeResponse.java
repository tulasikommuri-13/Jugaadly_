package com.jugaadly.market.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.jugaadly.market.enums.ExchangeStatus;

public record ExchangeResponse(

    Long id,
    Long requestId,
    Long listingId,
    String listingTitle,

    Long buyerId,
    String buyerName,

    Long supplierId,
    String supplierName,

    BigDecimal agreedQty,
    String unit,
    BigDecimal agreedUnitPrice,
    BigDecimal totalAmount,
    java.math.BigDecimal latitude,
    java.math.BigDecimal longitude,
    LocalDateTime pickupSlot,
    String collectionLocation,

    HandoverConfirmationResponse supplierConfirmation,
    HandoverConfirmationResponse buyerConfirmation,

    ExchangeStatus status,

    LocalDateTime completedAt,
    LocalDateTime createdAt,
    LocalDateTime updatedAt

) {}
