package com.jugaadly.market.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.jugaadly.market.enums.ExchangeStatus;

@Entity
@Table(name = "exchanges")
@Getter
@Setter
@NoArgsConstructor
public class Exchange {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", unique = true)
    private ExchangeRequest request;

    @Column(name = "agreed_qty", nullable = false,
            precision = 12, scale = 3)
    private BigDecimal agreedQty;

    @Column(name = "agreed_unit_price", precision = 12, scale = 2)
    private BigDecimal agreedUnitPrice;

    @Column(name = "total_amount", precision = 22, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "pickup_slot")
    private LocalDateTime pickupSlot;

    @Column(name = "collection_location")
    private String collectionLocation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ExchangeStatus status =
            ExchangeStatus.SCHEDULE_PENDING;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
