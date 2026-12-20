package com.jugaadly.market.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.jugaadly.market.dto.CreateExchangeIssueRequest;
import com.jugaadly.market.dto.ExchangeIssueResponse;
import com.jugaadly.market.security.AuthUser;
import com.jugaadly.market.service.ExchangeIssueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class ExchangeIssueController {
    private final ExchangeIssueService service;

    @PostMapping(value = "/api/exchanges/{id}/issues",
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ExchangeIssueResponse> create(
            @PathVariable Long id, @AuthenticationPrincipal AuthUser me,
            @Valid @RequestBody CreateExchangeIssueRequest dto) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(id, me.id(), dto, null));
    }

    @PostMapping(value = "/api/exchanges/{id}/issues",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ExchangeIssueResponse> createWithEvidence(
            @PathVariable Long id, @AuthenticationPrincipal AuthUser me,
            @Valid @RequestPart("data") CreateExchangeIssueRequest dto,
            @RequestPart(value = "evidence", required = false) MultipartFile evidence)
            throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(id, me.id(), dto, evidence));
    }

    @GetMapping("/api/exchanges/{id}/issues")
    public List<ExchangeIssueResponse> forExchange(
            @PathVariable Long id, @AuthenticationPrincipal AuthUser me) {
        return service.forExchange(id, me.id());
    }

    @GetMapping("/api/issues/mine")
    public List<ExchangeIssueResponse> mine(@AuthenticationPrincipal AuthUser me) {
        return service.mine(me.id());
    }

    @GetMapping("/api/exchanges/{exchangeId}/issues/{issueId}/evidence")
    public ResponseEntity<Map<String, String>> evidence(
            @PathVariable Long exchangeId, @PathVariable Long issueId,
            @AuthenticationPrincipal AuthUser me) {
        String url = service.evidenceUrl(issueId, me.id(), false);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(Map.of("url", url));
    }

    @GetMapping("/api/admin/issues/{id}/evidence")
    public ResponseEntity<Map<String, String>> adminEvidence(
            @PathVariable Long id, @AuthenticationPrincipal AuthUser me) {
        String url = service.evidenceUrl(id, me.id(), true);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(Map.of("url", url));
    }
}
