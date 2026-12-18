package com.jugaadly.market.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.jugaadly.market.dto.ExchangeResponse;
import com.jugaadly.market.dto.ResolutionRequest;
import com.jugaadly.market.entity.DisputeResolution;
import com.jugaadly.market.security.AuthUser;
import com.jugaadly.market.service.DisputeService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminDisputeController {

    private final DisputeService service;

    @GetMapping("/disputes")
    public ResponseEntity<List<ExchangeResponse>> getDisputes() {

        return ResponseEntity.ok(service.getDisputes());
    }

    @PostMapping("/exchanges/{id}/resolutions")
    public ResponseEntity<ExchangeResponse> resolve(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser me,
            @Valid @RequestBody ResolutionRequest dto) {

        return ResponseEntity.ok(
                service.resolve(id, me.id(), dto));
    }

    @GetMapping("/exchanges/{id}/resolutions")
    public ResponseEntity<List<DisputeResolution>> history(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.history(id));
    }
}
