package com.jugaadly.market.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import com.jugaadly.market.dto.BusinessProfileRequest;
import com.jugaadly.market.dto.BusinessProfileResponse;
import com.jugaadly.market.security.AuthUser;
import com.jugaadly.market.service.BusinessProfileService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/business-profiles/me")
@RequiredArgsConstructor
public class BusinessProfileController {

    private final BusinessProfileService service;

    @GetMapping
    public BusinessProfileResponse get(
            @AuthenticationPrincipal AuthUser me) {

        return service.get(me.id());
    }

    @PutMapping
    public BusinessProfileResponse put(
            @AuthenticationPrincipal AuthUser me,
            @Valid @RequestBody BusinessProfileRequest r) {

        return service.upsert(me.id(), r);
    }
}