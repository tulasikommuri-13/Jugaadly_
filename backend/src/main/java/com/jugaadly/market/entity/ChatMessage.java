package com.jugaadly.market.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "chat_messages",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {
            "request_id",
            "sender_id",
            "client_message_id"
        }
    )
)
@Getter
@Setter
@NoArgsConstructor
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_id", nullable = false)
    private Long requestId;

    @Column(name = "sender_id", nullable = false)
    private Long senderId;

    @Column(
        name = "client_message_id",
        nullable = false,
        length = 36,
        columnDefinition = "CHAR(36)"
    )
    private String clientMessageId;

    @Column(
        name = "message_text",
        nullable = false,
        columnDefinition = "TEXT"
    )
    private String messageText;

    @Column(name = "is_read", nullable = false)
    private Boolean read = false;

    @CreationTimestamp
    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;

    @Column(name = "read_at")
    private LocalDateTime readAt;
}
