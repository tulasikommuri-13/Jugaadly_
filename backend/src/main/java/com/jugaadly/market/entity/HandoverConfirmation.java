package com.jugaadly.market.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.CreationTimestamp;

import com.jugaadly.market.enums.ParticipantRole;

@Entity
@Table(name = "handover_confirmations",
       uniqueConstraints = @UniqueConstraint(
           columnNames = {"exchange_id", "participant_role"}
       ))
@Getter
@Setter
@NoArgsConstructor
public class HandoverConfirmation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exchange_id", nullable = false)
    private Long exchangeId;

    @Column(name = "confirmed_by_user_id", nullable = false)
    private Long confirmedByUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "participant_role", nullable = false, length = 30)
    private ParticipantRole participantRole;

    @Column(name = "actual_qty", nullable = false,
            precision = 12, scale = 3)
    private BigDecimal actualQty;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "proof_url", length = 2048)
    private String proofUrl;

    @CreationTimestamp
    @Column(name = "confirmed_at", updatable = false)
    private LocalDateTime confirmedAt;
}