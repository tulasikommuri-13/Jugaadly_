package com.jugaadly.market.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jugaadly.market.entity.Notification;
import com.jugaadly.market.security.AuthUser;
import com.jugaadly.market.service.NotificationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService service;

    @GetMapping
    public ResponseEntity<Page<Notification>> mine(
            @AuthenticationPrincipal AuthUser me,
            @PageableDefault(size = 20) Pageable pageable) {

        return ResponseEntity.ok(
                service.mine(me.id(), pageable));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<Void> markRead(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser me) {

        service.markRead(id, me.id());

        return ResponseEntity.noContent().build();
    }
}