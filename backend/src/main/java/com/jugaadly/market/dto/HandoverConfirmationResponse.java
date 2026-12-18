package com.jugaadly.market.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.jugaadly.market.enums.ParticipantRole;

public record HandoverConfirmationResponse(
        Long id,
        Long confirmedByUserId,
        ParticipantRole participantRole,
        BigDecimal actualQty,
        String notes,
        String proofUrl,
        LocalDateTime confirmedAt) {
}
