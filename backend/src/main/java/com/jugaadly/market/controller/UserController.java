package com.jugaadly.market.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.jugaadly.market.dto.UserResponse;
import com.jugaadly.market.dto.UserUpdateRequest;
import com.jugaadly.market.security.AuthUser;
import com.jugaadly.market.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/api/users/me")
    public UserResponse me(@AuthenticationPrincipal AuthUser me) {
        return userService.getUserById(me.id());
    }

    @PutMapping("/api/users/me")
    public UserResponse updateMe(
            @AuthenticationPrincipal AuthUser me,
            @Valid @RequestBody UserUpdateRequest req) {

        return userService.updateUserById(me.id(), req);
    }

    @DeleteMapping("/api/users/me")
    public ResponseEntity<Void> deactivateMe(
            @AuthenticationPrincipal AuthUser me) {

        userService.deleteUserById(me.id());

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/admin/users")
    public List<UserResponse> allUsers() {
        return userService.getAllUsers();
    }
}