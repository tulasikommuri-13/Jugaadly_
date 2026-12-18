package com.jugaadly.market.event;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RealtimeEventListener {

    private final SimpMessagingTemplate messagingTemplate;


    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT)
    public void handle(RealtimeEvent event) {

        Map<String, Object> envelope = new HashMap<>();

        envelope.put("type", event.type());
        envelope.put("payload", event.payload());
        envelope.put("sentAt", Instant.now().toString());

        for (Long userId : event.recipientIds()) {

            messagingTemplate.convertAndSendToUser(

                    String.valueOf(userId),

                    "/queue/jugaadly.events",

                    envelope);
        }
    }
}
