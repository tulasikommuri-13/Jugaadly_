package com.jugaadly.market.dto;

import com.jugaadly.market.enums.FlagStatus;

import jakarta.validation.constraints.NotNull;

public record FlagStatusRequest(

        @NotNull
        FlagStatus status

) {}
