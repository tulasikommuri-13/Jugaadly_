package com.jugaadly.market.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.jugaadly.market.enums.ResolutionType;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "dispute_resolutions")
@Getter
@Setter
@NoArgsConstructor
public class DisputeResolution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exchange_id", nullable = false)
    private Long exchangeId;

    @Column(name = "admin_id", nullable = false)
    private Long adminId;

    @Enumerated(EnumType.STRING)
    @Column(name = "resolution_type", nullable = false,
            length = 50, columnDefinition = "VARCHAR(50)")
    private ResolutionType resolutionType;

    @Column(name = "resolution_notes", columnDefinition = "TEXT")
    private String resolutionNotes;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
