package com.jugaadly.market.dto;

import com.jugaadly.market.enums.FlagReason;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateFlagRequest(

        @NotNull
        FlagReason reason,

        @Size(max = 2000)
        String details

) {}
