package com.jugaadly.market.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jugaadly.market.dto.ChatMessageResponse;
import com.jugaadly.market.dto.ChatPage;
import com.jugaadly.market.dto.SendMessageRequest;

import com.jugaadly.market.security.AuthUser;
import com.jugaadly.market.service.ChatService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/exchange-requests/{requestId}/messages")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService service;


    // Get chat history

    @GetMapping
    public ResponseEntity<ChatPage> history(

            @PathVariable Long requestId,

            @RequestParam(required = false)
            Long beforeId,

            @RequestParam(required = false)
            Long afterId,

            @RequestParam(defaultValue = "50")
            int limit,

            @AuthenticationPrincipal AuthUser me) {

        return ResponseEntity.ok(
                service.history(
                        requestId,
                        me.id(),
                        beforeId,
                        afterId,
                        limit));
    }


    // Send message

    @PostMapping
    public ResponseEntity<ChatMessageResponse> send(

            @PathVariable Long requestId,

            @Valid @RequestBody SendMessageRequest dto,

            @AuthenticationPrincipal AuthUser me) {

        ChatService.SendResult result =
                service.send(
                        requestId,
                        me.id(),
                        dto);

        if (result.created()) {

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(result.message());
        }

        return ResponseEntity.ok(result.message());
    }


    // Mark message as read

    @PatchMapping("/{messageId}/read")
    public ResponseEntity<ChatMessageResponse> markRead(

            @PathVariable Long requestId,

            @PathVariable Long messageId,

            @AuthenticationPrincipal AuthUser me) {

        return ResponseEntity.ok(
                service.markRead(
                        requestId,
                        messageId,
                        me.id()));
    }
}
