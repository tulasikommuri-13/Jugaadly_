package com.jugaadly.market.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.jugaadly.market.dto.CreateFlagRequest;
import com.jugaadly.market.dto.FlagStatusRequest;
import com.jugaadly.market.entity.ListingFlag;
import com.jugaadly.market.enums.FlagStatus;
import com.jugaadly.market.security.AuthUser;
import com.jugaadly.market.service.FlagService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FlagController {

    private final FlagService service;

    @PostMapping("/material-listings/{id}/flags")
    public ResponseEntity<ListingFlag> create(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser me,
            @Valid @RequestBody CreateFlagRequest dto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.create(id, me.id(), dto));
    }

    @GetMapping("/admin/flags")
    public ResponseEntity<List<ListingFlag>> getAll(
            @RequestParam(required = false) FlagStatus status) {

        return ResponseEntity.ok(service.getAll(status));
    }

    @PatchMapping("/admin/flags/{id}")
    public ResponseEntity<ListingFlag> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody FlagStatusRequest dto) {

        return ResponseEntity.ok(
                service.updateStatus(id, dto));
    }
}
