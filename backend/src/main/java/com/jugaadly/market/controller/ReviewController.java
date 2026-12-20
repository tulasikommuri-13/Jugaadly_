package com.jugaadly.market.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.jugaadly.market.dto.ReviewRequest;
import com.jugaadly.market.dto.ReviewResponse;
import com.jugaadly.market.security.AuthUser;
import com.jugaadly.market.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController @RequestMapping("/api/reviews") @RequiredArgsConstructor
public class ReviewController {
    private final ReviewService service;
    @GetMapping public List<ReviewResponse> mine(@AuthenticationPrincipal AuthUser me){return service.mine(me.id());}
    @GetMapping("/suppliers/{supplierId}")
    public List<ReviewResponse> supplierReviews(@PathVariable Long supplierId) {
        return service.forSupplier(supplierId);
    }
    @PostMapping("/exchanges/{exchangeId}")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(@PathVariable Long exchangeId,@AuthenticationPrincipal AuthUser me,@Valid @RequestBody ReviewRequest dto){return service.create(exchangeId,me.id(),dto);}
}
