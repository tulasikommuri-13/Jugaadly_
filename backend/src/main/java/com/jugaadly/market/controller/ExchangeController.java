package com.jugaadly.market.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import jakarta.validation.Valid;

import com.jugaadly.market.dto.ExchangeResponse;
import com.jugaadly.market.dto.ScheduleRequest;
import com.jugaadly.market.dto.HandoverRequest;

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

    @PostMapping("/{id}/handover")
    public ExchangeResponse handover(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser me,
            @Valid @RequestBody HandoverRequest dto) {

        return service.handover(id, me.id(), dto);
    }

    @PostMapping("/{id}/cancel")
    public ExchangeResponse cancel(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser me) {

        return service.cancel(id, me.id());
    }
}