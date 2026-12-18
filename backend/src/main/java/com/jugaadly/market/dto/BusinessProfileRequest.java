package com.jugaadly.market.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BusinessProfileRequest(

    @NotBlank
    @Size(max = 180)
    String organizationName,

    @Size(max = 100)
    String businessType,

    @Size(max = 255)
    String serviceArea,

    String address

) {}