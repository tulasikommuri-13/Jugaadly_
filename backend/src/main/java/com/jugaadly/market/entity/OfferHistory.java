package com.jugaadly.market.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

import org.hibernate.annotations.CreationTimestamp;

import com.jugaadly.market.enums.OfferStatus;

@Entity
@Table(name = "offer_history")
@Getter
@Setter
@NoArgsConstructor
public class OfferHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_id", nullable = false)
    private Long requestId;

    @Column(name = "offered_by_user_id", nullable = false)
    private Long offeredByUserId;

    @Column(name = "offered_qty", nullable = false,
            precision = 12, scale = 3)
    private BigDecimal offeredQty;

    @Column(name = "offered_unit_price", precision = 12, scale = 2)
    private BigDecimal offeredUnitPrice;

    @Column(columnDefinition = "TEXT")
    private String terms;

    @Enumerated(EnumType.STRING)
    @Column(name = "response_status", nullable = false,
            length = 30)
    private OfferStatus responseStatus = OfferStatus.PENDING;

    @Column(name = "offer_version", nullable = false)
    private Integer offerVersion;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
