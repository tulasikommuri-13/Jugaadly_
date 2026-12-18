package com.jugaadly.market.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jugaadly.market.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
}
