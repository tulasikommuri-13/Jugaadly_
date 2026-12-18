package com.jugaadly.market.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

import com.jugaadly.market.dto.*;
import com.jugaadly.market.security.AuthUser;
import com.jugaadly.market.service.ListingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class ListingController {

    private final ListingService service;

    @PostMapping("/api/material-listings")
    public ResponseEntity<ListingResponse> create(
            @AuthenticationPrincipal AuthUser me,
            @Valid @RequestBody ListingRequest r) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(me.id(), r));
    }

    @GetMapping("/api/material-listings")
    public Page<ListingResponse> search(
            ListingSearch q,

            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC)
            Pageable pageable) {

        return service.search(q, pageable);
    }

    @GetMapping("/api/material-listings/{id}")
    public ListingResponse get(@PathVariable Long id) {

        return service.get(id);
    }

    @PutMapping("/api/material-listings/{id}")
    public ListingResponse update(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser me,
            @Valid @RequestBody ListingRequest r) {

        return service.update(id, me.id(), r);
    }

    @PatchMapping("/api/material-listings/{id}/deactivate")
    public ResponseEntity<Void> deactivate(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser me) {

        service.deactivate(id, me.id());

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/listings/mine")
    public Page<ListingResponse> mine(
            @AuthenticationPrincipal AuthUser me,
            Pageable pageable) {

        return service.mine(me.id(), pageable);
    }
}