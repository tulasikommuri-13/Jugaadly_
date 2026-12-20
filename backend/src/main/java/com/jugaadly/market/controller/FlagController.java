package com.jugaadly.market.controller;

import java.util.List;
import java.io.IOException;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.jugaadly.market.dto.CreateFlagRequest;
import com.jugaadly.market.dto.FlagStatusRequest;
import com.jugaadly.market.dto.FlagResponse;
import com.jugaadly.market.enums.FlagStatus;
import com.jugaadly.market.security.AuthUser;
import com.jugaadly.market.enums.Role;
import com.jugaadly.market.service.FlagService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FlagController {

    private final FlagService service;

    @PostMapping("/material-listings/{id}/flags")
    public ResponseEntity<FlagResponse> create(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser me,
            @Valid @RequestBody CreateFlagRequest dto) throws IOException {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(id, me.id(), dto, null));
    }

    @PostMapping(value = "/material-listings/{id}/flags",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FlagResponse> createWithEvidence(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser me,
            @Valid @RequestPart("data") CreateFlagRequest dto,
            @RequestPart(value = "evidence", required = false) MultipartFile evidence)
            throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(id, me.id(), dto, evidence));
    }

    @GetMapping("/flags/mine")
    public ResponseEntity<List<FlagResponse>> mine(
            @AuthenticationPrincipal AuthUser me) {
        return ResponseEntity.ok(service.mine(me.id()));
    }

    @GetMapping("/flags/{id}/evidence")
    public ResponseEntity<Map<String, String>> evidence(
            @PathVariable Long id, @AuthenticationPrincipal AuthUser me) {
        String url = service.evidenceUrl(id, me.id(), me.role() == Role.ADMIN);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(Map.of("url", url));
    }

    @GetMapping("/admin/flags")
    public ResponseEntity<List<FlagResponse>> getAll(
            @RequestParam(required = false) FlagStatus status) {

        return ResponseEntity.ok(service.getAll(status));
    }

    @PatchMapping("/admin/flags/{id}")
    public ResponseEntity<FlagResponse> updateStatus(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser me,
            @Valid @RequestBody FlagStatusRequest dto) {

        return ResponseEntity.ok(
                service.updateStatus(id, me.id(), dto));
    }

    @GetMapping("/admin/flags/{id}/evidence")
    public ResponseEntity<Map<String, String>> adminEvidence(
            @PathVariable Long id, @AuthenticationPrincipal AuthUser me) {
        String url = service.evidenceUrl(id, me.id(), true);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(Map.of("url", url));
    }
}
