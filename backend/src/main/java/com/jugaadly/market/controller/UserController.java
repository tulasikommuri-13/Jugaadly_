
package com.jugaadly.market.controller;

import java.util.List;

import jakarta.validation.Valid;
import com.jugaadly.market.entity.User;
import com.jugaadly.market.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.jugaadly.market.dto.UserRegistrationRequest;
import com.jugaadly.market.dto.UserResponse;
import com.jugaadly.market.dto.UserUpdateRequest;
import com.jugaadly.market.service.UserService;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
	@Autowired
	private UserRepository userRepository;

    @Autowired
    private UserService userService;

    // Register user
    @PostMapping
    public ResponseEntity<UserResponse> registerUser(
            @Valid @RequestBody UserRegistrationRequest request) {

        UserResponse response = userService.registerUser(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all users
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        return ResponseEntity.ok(userService.getAllUsers());
    }

    // Get user by ID
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long id) {

        return ResponseEntity.ok(userService.getUserById(id));
    }

    // Update user by ID
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUserById(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request) {

        return ResponseEntity.ok(
                userService.updateUserById(id, request));
    }

    // Update user by email
    @PutMapping("/email/{email}")
    public ResponseEntity<UserResponse> updateUserByEmail(
            @PathVariable String email,
            @Valid @RequestBody UserUpdateRequest request) {

        return ResponseEntity.ok(
                userService.updateUserByEmail(email, request));
    }

 // Delete (deactivate) user by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUserById(@PathVariable Long id) {

        userService.deleteUserById(id);

        return ResponseEntity.noContent().build();
    }

    // Delete (deactivate) user by email
    @DeleteMapping("/email/{email}")
    public ResponseEntity<Void> deleteUserByEmail(
            @PathVariable String email) {

        userService.deleteUserByEmail(email);

        return ResponseEntity.noContent().build();
    }
}
