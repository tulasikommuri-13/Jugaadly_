package com.jugaadly.market.service;

import java.util.List;
import java.util.Map;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.jugaadly.market.entity.Notification;
import com.jugaadly.market.event.EmailNotificationEvent;
import com.jugaadly.market.event.RealtimeEvent;
import com.jugaadly.market.repository.NotificationRepository;
import com.jugaadly.market.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository repo;

    private final UserRepository userRepository;

    private final ApplicationEventPublisher publisher;

    @Transactional
    public void notify(Long userId, String title,
            String message, String eventType,
            Long referenceId) {

        Notification n = new Notification();

        n.setUserId(userId);
        n.setTitle(title);
        n.setMessage(message);
        n.setEventType(eventType);
        n.setReferenceId(referenceId);
        n.setRead(false);

        repo.saveAndFlush(n);

        publisher.publishEvent(new RealtimeEvent(

                "NOTIFICATION_UPDATED",

                Map.of(
                        "notificationId", n.getId(),
                        "reason", "CREATED"),

                List.of(userId)));

        userRepository.findById(userId)
                .filter(user -> Boolean.TRUE.equals(user.getActive()))
                .ifPresent(user -> {

                    publisher.publishEvent(
                            new EmailNotificationEvent(

                                    user.getEmail(),

                                    "Jugaadly - " + title,

                                    "Hello " + user.getName() + ",\n\n"
                                            + message
                                            + "\n\nRegards,\n"
                                            + "Team Jugaadly"));
                });
    }

    @Transactional(readOnly = true)
    public Page<Notification> mine(
            Long userId, Pageable pageable) {

        return repo.findByUserIdOrderByCreatedAtDesc(
                userId, pageable);
    }

    @Transactional
    public void markRead(Long id, Long userId) {

        Notification n = repo.findById(id)
                .filter(x -> x.getUserId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notification not found"));

        if (Boolean.TRUE.equals(n.getRead())) {
            return;
        }

        n.setRead(true);

        repo.saveAndFlush(n);

        publisher.publishEvent(new RealtimeEvent(

                "NOTIFICATION_UPDATED",

                Map.of(
                        "notificationId", n.getId(),
                        "reason", "READ"),

                List.of(userId)));
    }
}