package com.jugaadly.market.dto;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        String title,
        String message,
        String eventType,
        Long referenceId,
        boolean read,
        LocalDateTime createdAt) {
}
