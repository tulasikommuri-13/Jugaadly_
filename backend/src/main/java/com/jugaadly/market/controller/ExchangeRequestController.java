package com.jugaadly.market.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import com.jugaadly.market.dto.*;
import com.jugaadly.market.security.AuthUser;
import com.jugaadly.market.service.ExchangeRequestService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class ExchangeRequestController {

    private final ExchangeRequestService service;


    @PostMapping("/api/material-listings/{id}/requests")
    public ResponseEntity<RequestResponse> create(

            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser me,
            @Valid @RequestBody CreateRequestDto dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(id, me.id(), dto));
    }


    @GetMapping("/api/requests/mine")
    public List<RequestResponse> mine(
            @AuthenticationPrincipal AuthUser me) {

        return service.mine(me.id());
    }


    @GetMapping("/api/listings/mine/requests")
    public List<RequestResponse> incoming(
            @AuthenticationPrincipal AuthUser me) {

        return service.incoming(me.id());
    }


    @GetMapping("/api/exchange-requests/{id}/offers")
    public List<OfferResponse> history(

            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser me) {

        return service.history(id, me.id());
    }


    @PostMapping("/api/exchange-requests/{id}/offers")
    public ResponseEntity<OfferResponse> counter(

            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser me,
            @Valid @RequestBody CounterOfferDto dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.counter(id, me.id(), dto));
    }


    @PostMapping(
        "/api/exchange-requests/{id}/offers/{offerId}/response")
    public ResponseEntity<?> respond(

            @PathVariable Long id,
            @PathVariable Long offerId,
            @AuthenticationPrincipal AuthUser me,
            @Valid @RequestBody OfferDecisionDto dto) {

        if (dto.accept()) {

            return ResponseEntity.ok(
                    service.acceptOffer(
                            id, offerId, me.id()));
        }

        return ResponseEntity.ok(
                service.rejectOffer(
                        id, offerId, me.id()));
    }
}