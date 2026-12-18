package com.jugaadly.market.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.jugaadly.market.entity.ChatMessage;

public interface ChatMessageRepository
        extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findByRequestIdOrderByIdDesc(
            Long requestId,
            Pageable pageable);

    List<ChatMessage> findByRequestIdAndIdLessThanOrderByIdDesc(
            Long requestId,
            Long beforeId,
            Pageable pageable);

    List<ChatMessage> findByRequestIdAndIdGreaterThanOrderByIdAsc(
            Long requestId,
            Long afterId,
            Pageable pageable);

    Optional<ChatMessage> findByRequestIdAndSenderIdAndClientMessageId(
            Long requestId,
            Long senderId,
            String clientMessageId);

    Optional<ChatMessage> findByIdAndRequestId(
            Long id,
            Long requestId);

    long countByRequestIdAndReadFalseAndSenderIdNot(
            Long requestId,
            Long senderId);

    long countBySenderIdAndCreatedAtAfter(
            Long senderId,
            LocalDateTime createdAt);
}
