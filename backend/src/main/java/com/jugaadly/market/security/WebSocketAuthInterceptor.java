package com.jugaadly.market.security;

import java.security.Principal;
import java.time.Instant;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import com.jugaadly.market.entity.User;
import com.jugaadly.market.repository.UserRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class WebSocketAuthInterceptor
        implements ChannelInterceptor {

    private final JwtService jwtService;
    private final UserRepository userRepository;


    private record SocketPrincipal(
            String name,
            Instant expiresAt) implements Principal {

        @Override
        public String getName() {

            return name;
        }
    }


    @Override
    public Message<?> preSend(
            Message<?> message,
            MessageChannel channel) {

        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(
                        message,
                        StompHeaderAccessor.class);

        if (accessor == null) {

            return message;
        }

        StompCommand command = accessor.getCommand();


        // Authenticate WebSocket connection

        if (command == StompCommand.CONNECT
                || command == StompCommand.STOMP) {

            String header =
                    accessor.getFirstNativeHeader(
                            "Authorization");

            if (header == null
                    || !header.startsWith("Bearer ")) {

                throw new AccessDeniedException(
                        "Missing JWT token");
            }

            try {

                Claims claims =
                        jwtService.parse(header.substring(7));

                Long userId =
                        Long.valueOf(claims.getSubject());

                User user = userRepository
                        .findById(userId)
                        .filter(User::getActive)
                        .orElseThrow(() ->
                                new AccessDeniedException(
                                        "Invalid or inactive user"));

                accessor.setUser(
                        new SocketPrincipal(
                                String.valueOf(user.getId()),
                                claims.getExpiration().toInstant()));

            } catch (JwtException | IllegalArgumentException ex) {

                throw new AccessDeniedException(
                        "Invalid or expired JWT token");
            }

            return message;
        }


        // Allow connection cleanup

        if (command == StompCommand.DISCONNECT
                || command == null) {

            return message;
        }


        // Validate authenticated connection

        if (!(accessor.getUser()
                instanceof SocketPrincipal principal)) {

            throw new AccessDeniedException(
                    "Unauthorized WebSocket connection");
        }

        if (!Instant.now().isBefore(principal.expiresAt())) {

            throw new AccessDeniedException(
                    "JWT token expired");
        }


        // Allow only private event subscription

        if (command == StompCommand.SUBSCRIBE) {

            if (!"/user/queue/jugaadly.events"
                    .equals(accessor.getDestination())) {

                throw new AccessDeniedException(
                        "Subscription not permitted");
            }

            return message;
        }


        // Allow unsubscribe

        if (command == StompCommand.UNSUBSCRIBE) {

            return message;
        }


        // Prevent clients from publishing events directly

        throw new AccessDeniedException(
                "WebSocket command not permitted");
    }
}
