
package com.jugaadly.market.service;

import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.jugaadly.market.dto.UserRegistrationRequest;
import com.jugaadly.market.dto.UserResponse;
import com.jugaadly.market.dto.UserUpdateRequest;
import com.jugaadly.market.entity.User;
import com.jugaadly.market.enums.Role;
import com.jugaadly.market.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse registerUser(UserRegistrationRequest request) {

        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Email is already registered"
            );
        }

        User user = new User();

        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPasswordHash(
            passwordEncoder.encode(request.getPassword())
        );
        user.setPhone(request.getPhone());
        user.setRole(Role.USER);
        user.setActive(true);

        User savedUser = userRepository.save(user);

        return toResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id)
                .filter(User::getActive)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        return toResponse(user);
    }
 // Update user by ID
    @Transactional
    public UserResponse updateUserById(Long id, UserUpdateRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        return updateUserDetails(user, request);
    }


    // Update user by email
    @Transactional
    public UserResponse updateUserByEmail(String email, UserUpdateRequest request) {

        User user = userRepository.findByEmail(
                email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        return updateUserDetails(user, request);
    }


    // Common update logic
    private UserResponse updateUserDetails(
            User user, UserUpdateRequest request) {

        if (request.getName() != null) {
            if (request.getName().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Name cannot be empty");
            }
            user.setName(request.getName().trim());
        }

        if (request.getEmail() != null) {
            String newEmail = request.getEmail().trim()
                    .toLowerCase(Locale.ROOT);

            if (newEmail.isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Email cannot be empty");
            }

            boolean emailUsed = userRepository.findByEmail(newEmail)
                    .filter(existing -> !existing.getId().equals(user.getId()))
                    .isPresent();

            if (emailUsed) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Email is already registered");
            }

            user.setEmail(newEmail);
        }

        if (request.getPhone() != null) {
            user.setPhone(request.getPhone().trim());
        }

        if (request.getPassword() != null) {
            if (request.getPassword().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Password cannot be empty");
            }

            user.setPasswordHash(
                    passwordEncoder.encode(request.getPassword()));
        }

        return toResponse(userRepository.save(user));
    }


    // Delete user by ID
 // Delete (deactivate) user by ID
    @Transactional
    public void deleteUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        user.setActive(false);
        userRepository.save(user);
    }

    // Delete (deactivate) user by email
    @Transactional
    public void deleteUserByEmail(String email) {

        User user = userRepository.findByEmail(
                email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        user.setActive(false);
        userRepository.save(user);
    }

    public UserResponse toResponse(User user)  {

        return new UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getPhone(),
            user.getRole().name(),
            user.getActive(),
            user.getCreatedAt(),
            user.getUpdatedAt()
        );
    }
}
