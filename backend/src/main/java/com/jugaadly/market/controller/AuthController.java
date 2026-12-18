package com.jugaadly.market.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.jugaadly.market.dto.AuthResponse;
import com.jugaadly.market.dto.LoginRequest;
import com.jugaadly.market.dto.UserRegistrationRequest;
import com.jugaadly.market.dto.UserResponse;
import com.jugaadly.market.service.AuthService;
import com.jugaadly.market.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody UserRegistrationRequest req) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.registerUser(req));
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest req) {

        return authService.login(req);
    }
}