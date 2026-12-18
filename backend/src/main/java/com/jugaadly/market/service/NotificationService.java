package com.jugaadly.market.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.jugaadly.market.entity.Notification;
import com.jugaadly.market.repository.NotificationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository repo;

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

        repo.save(n);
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

        n.setRead(true);

        repo.save(n);
    }
}