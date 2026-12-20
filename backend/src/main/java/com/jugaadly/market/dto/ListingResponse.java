package com.jugaadly.market.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.jugaadly.market.enums.Unit;
import com.jugaadly.market.enums.ConditionGrade;
import com.jugaadly.market.enums.ListingStatus;

public record ListingResponse(

    Long id,

    Long supplierId,

    String supplierName,

    Double supplierAverageRating,

    Long supplierReviewCount,

    Long categoryId,

    Long subcategoryId,

    String categoryName,

    String subcategoryName,

    String title,

    String description,

    String composition,

    String dimensions,

    BigDecimal quantityTotal,

    BigDecimal quantityAvailable,

    BigDecimal quantityReserved,

    BigDecimal quantityExchanged,

    BigDecimal pricePerUnit,

    Unit unit,

    ConditionGrade conditionGrade,

    String location,

    BigDecimal latitude,

    BigDecimal longitude,

    LocalDate availableFrom,

    LocalDate availableUntil,

    String pickupDetails,

    ListingStatus status,

    LocalDateTime createdAt

) {}
