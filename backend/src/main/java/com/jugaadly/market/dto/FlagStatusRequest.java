package com.jugaadly.market.dto;

import com.jugaadly.market.enums.FlagStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record FlagStatusRequest(

        @NotNull FlagStatus status,
        @Size(max = 2000) String resolutionRemarks

) {}
