package com.jugaadly.market.service;

import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.jugaadly.market.dto.NotificationResponse;
import com.jugaadly.market.entity.Notification;
import com.jugaadly.market.repository.NotificationRepository;
import com.jugaadly.market.repository.UserRepository;
import com.jugaadly.market.event.RealtimeEvent;
import com.jugaadly.market.event.MarketplaceEmailEvent;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notifications;
    private final ApplicationEventPublisher events;
    private final UserRepository users;

    @Transactional
    public void create(Long userId, String title, String message,
            String eventType, Long referenceId) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setEventType(eventType);
        notification.setReferenceId(referenceId);
        notifications.save(notification);
        events.publishEvent(new RealtimeEvent("NOTIFICATION_CREATED",
                toResponse(notification), List.of(userId)));
        if (List.of("REQUEST_CREATED", "REQUEST_ACCEPTED", "REQUEST_REJECTED",
                "PICKUP_SCHEDULE_UPDATED", "EXCHANGE_COMPLETED").contains(eventType)) {
            users.findById(userId).map(user -> user.getEmail())
                    .filter(email -> email != null && !email.isBlank())
                    .ifPresent(email -> events.publishEvent(
                            new MarketplaceEmailEvent(email, title, message)));
        }
    }

    /** Alias retained for the imported teammate modules. */
    @Transactional
    public void notify(Long userId, String title, String message,
            String eventType, Long referenceId) {
        create(userId, title, message, eventType, referenceId);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> mine(Long userId) {
        return notifications.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public NotificationResponse markRead(Long id, Long userId) {
        Notification notification = notifications.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Notification not found"));
        if (!notification.getUserId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "This notification belongs to another user");
        }
        notification.setRead(true);
        return toResponse(notification);
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(notification.getId(),
                notification.getTitle(), notification.getMessage(),
                notification.getEventType(), notification.getReferenceId(),
                notification.isRead(), notification.getCreatedAt());
    }
}
