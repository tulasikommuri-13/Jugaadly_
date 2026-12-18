package com.jugaadly.market.dto;

import com.jugaadly.market.enums.VerificationStatus;

public record BusinessProfileResponse(

    Long id,
    String organizationName,
    String businessType,
    VerificationStatus verificationStatus,
    String serviceArea,
    String address

) {}