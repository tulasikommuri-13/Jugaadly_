package com.jugaadly.market.dto;

import com.jugaadly.market.enums.ConditionGrade;

public record ListingSearch(

    String keyword,
    Long categoryId,
    Long subcategoryId,
    ConditionGrade condition,
    String location

) {}