package com.jugaadly.market.event;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.jugaadly.market.service.EmailService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(
        name = "jugaadly.mail.notifications.enabled",
        havingValue = "true")
public class EmailNotificationListener {

    private final EmailService emailService;

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT)
    public void handleEmail(EmailNotificationEvent event) {

        try {

            emailService.sendEmail(
                    event.to(),
                    event.subject(),
                    event.body());

            log.info("Jugaadly notification email sent successfully");

        } catch (MailException e) {

            log.warn("Email notification failed: {}",
                    e.getClass().getSimpleName());
        }
    }
}