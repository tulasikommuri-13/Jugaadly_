package com.jugaadly.market.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.*;

import com.jugaadly.market.enums.Unit;
import com.jugaadly.market.enums.ConditionGrade;

public record ListingRequest(

    @NotNull
    Long subcategoryId,

    @NotBlank
    @Size(max = 180)
    String title,

    @NotBlank
    String description,

    @Size(max = 255)
    String composition,

    @Size(max = 255)
    String dimensions,

    @NotNull
    @DecimalMin("0.001")
    BigDecimal quantityTotal,

    @NotNull
    Unit unit,

    @NotNull
    ConditionGrade conditionGrade,

    @NotBlank
    @Size(max = 255)
    String location,

    BigDecimal latitude,

    BigDecimal longitude,

    LocalDate availableFrom,

    LocalDate availableUntil,

    String pickupDetails

) {}