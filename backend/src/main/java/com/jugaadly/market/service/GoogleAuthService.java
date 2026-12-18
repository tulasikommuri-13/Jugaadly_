package com.jugaadly.market.service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.Locale;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;

import com.jugaadly.market.dto.AuthResponse;
import com.jugaadly.market.dto.GoogleLoginRequest;
import com.jugaadly.market.entity.User;
import com.jugaadly.market.enums.Role;
import com.jugaadly.market.repository.UserRepository;
import com.jugaadly.market.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GoogleAuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserService userService;

    @Value("${jugaadly.google.client-id:}")
    private String clientId;

    @Transactional
    public AuthResponse login(GoogleLoginRequest req)
            throws GeneralSecurityException, IOException {

        if (clientId == null || clientId.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Google login is not configured");
        }

        GoogleIdTokenVerifier verifier =
                new GoogleIdTokenVerifier.Builder(
                        new NetHttpTransport(),
                        GsonFactory.getDefaultInstance())
                        .setAudience(
                                Collections.singletonList(clientId))
                        .build();

        GoogleIdToken token;

        try {

            token = verifier.verify(req.idToken());

        } catch (IllegalArgumentException e) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid Google ID token");

        } catch (GeneralSecurityException | IOException e) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Google authentication temporarily unavailable");
        }

        if (token == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid Google ID token");
        }

        GoogleIdToken.Payload payload = token.getPayload();

        if (!Boolean.TRUE.equals(payload.getEmailVerified())
                || payload.getEmail() == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Google email is not verified");
        }

        String googleId = payload.getSubject();

        String email = payload.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository.findByGoogleId(googleId)
                .orElse(null);

        if (user == null) {

            if (userRepository.existsByEmail(email)) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Account already exists. Login using your password");
            }

            user = new User();

            String name = (String) payload.get("name");

            if (name == null || name.isBlank()) {
                name = email.split("@")[0];
            }

            user.setName(name.substring(
                    0, Math.min(name.length(), 120)));

            user.setEmail(email);
            user.setGoogleId(googleId);
            user.setRole(Role.USER);
            user.setActive(true);

            user.setPasswordHash(
                    passwordEncoder.encode(
                            UUID.randomUUID().toString()));

            user = userRepository.save(user);
        }

        if (!Boolean.TRUE.equals(user.getActive())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Account is inactive");
        }

        return new AuthResponse(
                jwtService.generate(user),
                "Bearer",
                jwtService.expirySeconds(),
                userService.toResponse(user));
    }
}