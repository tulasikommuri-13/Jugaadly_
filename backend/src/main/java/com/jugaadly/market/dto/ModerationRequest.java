package com.jugaadly.market.dto;

import com.jugaadly.market.enums.ModerationActionType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ModerationRequest(

        @Positive
        Long flagId,

        @NotNull
        ModerationActionType actionType,

        @Size(max = 2000)
        String notes

) {}
