package com.jugaadly.market.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.jugaadly.market.dto.ModerationRequest;
import com.jugaadly.market.entity.ModerationAction;
import com.jugaadly.market.security.AuthUser;
import com.jugaadly.market.service.ModerationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/listings")
@RequiredArgsConstructor
public class AdminModerationController {

    private final ModerationService service;

    @PostMapping("/{id}/moderation-actions")
    public ResponseEntity<ModerationAction> moderate(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser me,
            @Valid @RequestBody ModerationRequest dto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.moderate(id, me.id(), dto));
    }

    @GetMapping("/{id}/moderation-actions")
    public ResponseEntity<List<ModerationAction>> history(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.history(id));
    }
}