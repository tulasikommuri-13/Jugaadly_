package com.jugaadly.market.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import jakarta.validation.Valid;

import com.jugaadly.market.dto.ExchangeResponse;
import com.jugaadly.market.dto.ScheduleRequest;
import com.jugaadly.market.dto.HandoverRequest;

import com.jugaadly.market.enums.ParticipantRole;
import com.jugaadly.market.enums.Role;

import com.jugaadly.market.security.AuthUser;
import com.jugaadly.market.service.ExchangeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/exchanges")
@RequiredArgsConstructor
public class ExchangeController {

    private final ExchangeService service;

    @GetMapping("/mine")
    public List<ExchangeResponse> mine(
            @AuthenticationPrincipal AuthUser me) {

        return service.mine(me.id());
    }

    @GetMapping("/{id}")
    public ExchangeResponse get(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser me) {

        return service.get(id, me.id());
    }

    @PostMapping("/{id}/schedule")
    public ExchangeResponse schedule(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser me,
            @Valid @RequestBody ScheduleRequest dto) {

        return service.schedule(id, me.id(), dto);
    }

    // Handover without photo

    @PostMapping(
            value = "/{id}/handover",
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public ExchangeResponse handover(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser me,
            @Valid @RequestBody HandoverRequest dto) {

        return service.handover(
                id, me.id(), dto);
    }

    // Handover with photo

    @PostMapping(
            value = "/{id}/handover",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ExchangeResponse handoverWithProof(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser me,
            @Valid @RequestPart("data") HandoverRequest dto,
            @RequestPart("file") MultipartFile file) {

        return service.handover(
                id, me.id(), dto, file);
    }

    // Secure proof download

    @GetMapping("/{id}/handover/proof/{role}")
    public ResponseEntity<Map<String, String>> getProof(
            @PathVariable Long id,
            @PathVariable ParticipantRole role,
            @AuthenticationPrincipal AuthUser me) {

        String url = service.getHandoverProof(
                id,
                me.id(),
                role,
                me.role() == Role.ADMIN);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(Map.of("url", url));
    }

    @PostMapping("/{id}/cancel")
    public ExchangeResponse cancel(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser me) {

        return service.cancel(id, me.id());
    }
}