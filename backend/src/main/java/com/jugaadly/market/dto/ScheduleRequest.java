package com.jugaadly.market.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ScheduleRequest(

    @NotNull
    @Future
    LocalDateTime pickupSlot,

    @NotBlank
    String collectionLocation

) {}