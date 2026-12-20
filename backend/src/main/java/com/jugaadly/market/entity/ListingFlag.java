package com.jugaadly.market.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.jugaadly.market.enums.FlagStatus;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "listing_flags")
@Getter
@Setter
@NoArgsConstructor
public class ListingFlag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "listing_id", nullable = false)
    private Long listingId;

    @Column(name = "reporter_id", nullable = false)
    private Long reporterId;

    // Historical rows may contain free-form reason text; preserve it verbatim.
    @Column(nullable = false, length = 80)
    private String reason;

    @Column(columnDefinition = "TEXT")
    private String details;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30, columnDefinition = "VARCHAR(30)")
    private FlagStatus status = FlagStatus.OPEN;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "reviewed_by_admin_id")
    private Long reviewedByAdminId;

    @Column(name = "resolution_remarks", columnDefinition = "TEXT")
    private String resolutionRemarks;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "evidence_public_id", length = 512)
    private String evidencePublicId;

    @Column(name = "evidence_resource_type", length = 30)
    private String evidenceResourceType;
}
