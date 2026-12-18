package com.jugaadly.market.event;

public record EmailNotificationEvent(

        String to,
        String subject,
        String body

) {
}