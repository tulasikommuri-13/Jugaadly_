package com.jugaadly.market.dto;

import java.math.BigDecimal;

import com.jugaadly.market.enums.ConditionGrade;
import com.jugaadly.market.enums.Unit;

public record ListingSearch(

    String keyword,
    Long categoryId,
    Long subcategoryId,
    ConditionGrade condition,
    String location,
    BigDecimal minQuantity,
    BigDecimal maxQuantity,
    Unit unit,
    BigDecimal minPrice,
    BigDecimal maxPrice,
    BigDecimal originLatitude,
    BigDecimal originLongitude

) {}
