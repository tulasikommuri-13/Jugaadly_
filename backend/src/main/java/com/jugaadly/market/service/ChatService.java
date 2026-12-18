package com.jugaadly.market.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.jugaadly.market.dto.ChatMessageResponse;
import com.jugaadly.market.dto.ChatPage;
import com.jugaadly.market.dto.SendMessageRequest;

import com.jugaadly.market.entity.ChatMessage;
import com.jugaadly.market.entity.ExchangeRequest;

import com.jugaadly.market.enums.ExchangeStatus;

import com.jugaadly.market.event.RealtimeEvent;

import com.jugaadly.market.repository.ChatMessageRepository;
import com.jugaadly.market.repository.ExchangeRequestRepository;
import com.jugaadly.market.repository.ExchangeRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository messages;

    private final ExchangeRequestRepository requests;

    private final ExchangeRepository exchanges;

    private final ApplicationEventPublisher events;
    private final NotificationService notifications;


    // Get chat history

    @Transactional(readOnly = true)
    public ChatPage history(
            Long requestId,
            Long userId,
            Long beforeId,
            Long afterId,
            int limit) {

        ExchangeRequest r = findRequest(requestId);

        checkParticipant(r, userId);

        if (limit < 1 || limit > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Limit must be between 1 and 100");
        }

        if (beforeId != null && afterId != null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Use either beforeId or afterId");
        }

        PageRequest pageable =
                PageRequest.of(0, limit + 1);

        List<ChatMessage> rows;

        if (beforeId != null) {

            rows = messages
                    .findByRequestIdAndIdLessThanOrderByIdDesc(
                            requestId,
                            beforeId,
                            pageable);

        } else if (afterId != null) {

            rows = messages
                    .findByRequestIdAndIdGreaterThanOrderByIdAsc(
                            requestId,
                            afterId,
                            pageable);

        } else {

            rows = messages
                    .findByRequestIdOrderByIdDesc(
                            requestId,
                            pageable);
        }

        boolean hasMore = rows.size() > limit;

        List<ChatMessage> result = new ArrayList<>(
                rows.subList(
                        0,
                        Math.min(rows.size(), limit)));

        if (afterId == null) {

            Collections.reverse(result);
        }

        return new ChatPage(

                result.stream()
                        .map(this::toResponse)
                        .toList(),

                hasMore);
    }


    // Result of sending a message

    public record SendResult(

            ChatMessageResponse message,

            boolean created

    ) {
    }


    // Send chat message

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public SendResult send(
            Long requestId,
            Long userId,
            SendMessageRequest dto) {

        ExchangeRequest r = requests
                .findByIdForUpdate(requestId)
                .orElseThrow(() ->
                        notFound("Exchange request not found"));

        checkParticipant(r, userId);

        String clientMessageId =
                dto.clientMessageId()
                        .toLowerCase(Locale.ROOT);

        String text = dto.messageText().strip();


        // Validate message length

        if (text.isEmpty() || text.length() > 2000) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Message must contain 1 to 2000 characters");
        }


        // Prevent duplicate messages

        Optional<ChatMessage> existing = messages
                .findByRequestIdAndSenderIdAndClientMessageId(
                        requestId,
                        userId,
                        clientMessageId);

        if (existing.isPresent()) {

            ChatMessage previous = existing.get();

            if (!previous.getMessageText().equals(text)) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Client message ID already used");
            }

            return new SendResult(
                    toResponse(previous),
                    false);
        }


        // Prevent messages in closed conversations

        if (!isOpen(r)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Chat thread is closed");
        }


        // Rate limit: 20 messages per minute

        long recentMessages =
                messages.countBySenderIdAndCreatedAtAfter(
                        userId,
                        LocalDateTime.now().minusMinutes(1));

        if (recentMessages >= 20) {

            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Message limit exceeded. Try again later");
        }


        // Create new chat message

        ChatMessage message = new ChatMessage();

        message.setRequestId(requestId);

        message.setSenderId(userId);

        message.setClientMessageId(clientMessageId);

        message.setMessageText(text);

        message.setRead(false);

        messages.saveAndFlush(message);

        Long recipientId = r.getBuyer().getId().equals(userId)
                ? r.getListing().getSupplier().getId()
                : r.getBuyer().getId();
        notifications.notify(recipientId, "New message",
                text.length() > 160 ? text.substring(0, 157) + "..." : text,
                "NEW_MESSAGE", requestId);


        // Convert saved message into response DTO

        ChatMessageResponse response =
                toResponse(message);


        // Publish real-time event to buyer and supplier

        events.publishEvent(

                new RealtimeEvent(

                        "CHAT_MESSAGE_CREATED",

                        response,

                        participants(r)));

        return new SendResult(
                response,
                true);
    }


    // Mark message as read

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ChatMessageResponse markRead(
            Long requestId,
            Long messageId,
            Long userId) {

        ExchangeRequest r = requests
                .findByIdForUpdate(requestId)
                .orElseThrow(() ->
                        notFound("Exchange request not found"));

        checkParticipant(r, userId);

        ChatMessage message = messages
                .findByIdAndRequestId(
                        messageId,
                        requestId)
                .orElseThrow(() ->
                        notFound("Message not found"));


        // Only receiver can mark message as read

        if (message.getSenderId().equals(userId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot mark your own message as read");
        }


        // Update read status only once

        if (!Boolean.TRUE.equals(message.getRead())) {

            message.setRead(true);

            message.setReadAt(LocalDateTime.now());

            messages.save(message);


            // Publish real-time read receipt

            events.publishEvent(

                    new RealtimeEvent(

                            "CHAT_MESSAGE_READ",

                            toResponse(message),

                            participants(r)));
        }

        return toResponse(message);
    }


    // Check whether conversation is open

    private boolean isOpen(ExchangeRequest r) {

        return switch (r.getStatus()) {

            case PENDING, COUNTERED -> true;

            case REJECTED, CANCELLED -> false;

            case ACCEPTED -> exchanges

                    .findByRequestId(r.getId())

                    .map(e ->
                            e.getStatus()
                                    != ExchangeStatus.COMPLETED

                            && e.getStatus()
                                    != ExchangeStatus.CANCELLED)

                    .orElse(false);
        };
    }


    // Get buyer and supplier IDs

    private List<Long> participants(
            ExchangeRequest r) {

        return List.of(

                r.getBuyer().getId(),

                r.getListing()
                        .getSupplier().getId());
    }


    // Find exchange request

    private ExchangeRequest findRequest(
            Long requestId) {

        return requests.findById(requestId)

                .orElseThrow(() ->
                        notFound("Exchange request not found"));
    }


    // Check participant authorization

    private void checkParticipant(
            ExchangeRequest r,
            Long userId) {

        if (!r.isParticipant(userId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not a participant in this chat");
        }
    }


    // Convert entity into response DTO

    private ChatMessageResponse toResponse(
            ChatMessage message) {

        return new ChatMessageResponse(

                message.getId(),

                message.getRequestId(),

                message.getSenderId(),

                message.getClientMessageId(),

                message.getMessageText(),

                message.getRead(),

                message.getCreatedAt(),

                message.getReadAt());
    }


    // 404 exception

    private ResponseStatusException notFound(
            String message) {

        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                message);
    }
}
