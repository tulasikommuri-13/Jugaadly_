package com.jugaadly.market.event;

import java.util.List;

public record UserNotificationEvent(List<Long> recipientIds, String title,
        String message, String eventType, Long referenceId) {}
