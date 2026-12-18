package com.jugaadly.market.dto;

import java.time.LocalDateTime;

public record ChatMessageResponse(

        Long id,

        Long requestId,

        Long senderId,

        String clientMessageId,

        String messageText,

        Boolean read,

        LocalDateTime createdAt,

        LocalDateTime readAt

) {
}
