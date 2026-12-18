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
    @DecimalMin("0.01")
    @Digits(integer = 10, fraction = 2)
    BigDecimal pricePerUnit,

    @NotNull
    Unit unit,

    @NotNull
    ConditionGrade conditionGrade,

    @NotBlank
    @Size(max = 255)
    String location,

    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    BigDecimal latitude,

    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    BigDecimal longitude,

    LocalDate availableFrom,

    LocalDate availableUntil,

    String pickupDetails

) {}
