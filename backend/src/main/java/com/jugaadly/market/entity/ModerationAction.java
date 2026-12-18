package com.jugaadly.market.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.jugaadly.market.enums.ModerationActionType;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "moderation_actions")
@Getter
@Setter
@NoArgsConstructor
public class ModerationAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "listing_id", nullable = false)
    private Long listingId;

    @Column(name = "admin_id", nullable = false)
    private Long adminId;

    @Column(name = "flag_id")
    private Long flagId;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false,
            length = 50, columnDefinition = "VARCHAR(50)")
    private ModerationActionType actionType;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
