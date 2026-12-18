package com.jugaadly.market.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jugaadly.market.dto.NotificationResponse;
import com.jugaadly.market.security.AuthUser;
import com.jugaadly.market.service.NotificationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService service;

    @GetMapping
    public List<NotificationResponse> mine(@AuthenticationPrincipal AuthUser me) {
        return service.mine(me.id());
    }

    @PatchMapping("/{id}/read")
    public NotificationResponse markRead(@PathVariable Long id,
            @AuthenticationPrincipal AuthUser me) {
        return service.markRead(id, me.id());
    }
}
