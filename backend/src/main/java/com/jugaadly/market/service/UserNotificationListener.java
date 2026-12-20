package com.jugaadly.market.service;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import com.jugaadly.market.event.UserNotificationEvent;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserNotificationListener {
    private final NotificationService notifications;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void notifyUsers(UserNotificationEvent event) {
        for (Long userId : event.recipientIds()) {
            notifications.create(userId, event.title(), event.message(),
                    event.eventType(), event.referenceId());
        }
    }
}
