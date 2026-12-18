package com.jugaadly.market.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.jugaadly.market.enums.RequestStatus;

@Entity
@Table(name = "exchange_requests")
@Getter
@Setter
@NoArgsConstructor
public class ExchangeRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id")
    private MaterialListing listing;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "buyer_id")
    private User buyer;

    @Column(name = "requested_qty", nullable = false,
            precision = 12, scale = 3)
    private BigDecimal requestedQty;

    @Column(name = "quoted_unit_price", precision = 12, scale = 2)
    private BigDecimal quotedUnitPrice;

    @Column(name = "total_amount", precision = 22, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "preferred_pickup_slot")
    private LocalDateTime preferredPickupSlot;

    @Column(name = "buyer_message", columnDefinition = "TEXT")
    private String buyerMessage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RequestStatus status = RequestStatus.PENDING;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public boolean isParticipant(Long userId) {

        return buyer.getId().equals(userId) ||
                listing.getSupplier().getId().equals(userId);
    }
}
