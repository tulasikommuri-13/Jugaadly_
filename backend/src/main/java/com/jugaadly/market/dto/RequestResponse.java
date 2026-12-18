package com.jugaadly.market.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.jugaadly.market.enums.RequestStatus;

public record RequestResponse(

    Long id,
    Long listingId,
    String listingTitle,

    Long buyerId,
    String buyerName,

    Long supplierId,
    String supplierName,

    BigDecimal requestedQty,
    BigDecimal quotedUnitPrice,
    BigDecimal totalAmount,
    LocalDateTime preferredPickupSlot,
    String buyerMessage,
    RequestStatus status,

    OfferResponse latestOffer,
    Long exchangeId,

    LocalDateTime createdAt,
    LocalDateTime updatedAt

) {}
