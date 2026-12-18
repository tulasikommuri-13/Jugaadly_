package com.jugaadly.market.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.jugaadly.market.event.MarketplaceEmailEvent;

@Component
@ConditionalOnProperty(name = "jugaadly.mail.enabled", havingValue = "true")
public class MarketplaceEmailListener {

    private static final Logger log = LoggerFactory.getLogger(MarketplaceEmailListener.class);
    private final JavaMailSender mailSender;

    @Value("${jugaadly.mail.from:}")
    private String from;

    public MarketplaceEmailListener(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void send(MarketplaceEmailEvent event) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            if (from != null && !from.isBlank()) message.setFrom(from);
            message.setTo(event.recipient());
            message.setSubject(event.subject());
            message.setText(event.body());
            mailSender.send(message);
        } catch (RuntimeException failure) {
            log.warn("Could not deliver marketplace email for subject '{}': {}",
                    event.subject(), failure.getMessage());
        }
    }
}
