package com.jugaadly.market.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

import org.hibernate.annotations.CreationTimestamp;

import com.jugaadly.market.enums.MovementType;

@Entity
@Table(name = "inventory_movements")
@Getter
@Setter
@NoArgsConstructor
public class InventoryMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "listing_id", nullable = false)
    private Long listingId;

    @Column(name = "exchange_id")
    private Long exchangeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "movement_type", nullable = false,
            length = 20)
    private MovementType type;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantity;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public static InventoryMovement of(
            Long listingId,
            Long exchangeId,
            MovementType type,
            BigDecimal quantity) {

        InventoryMovement m = new InventoryMovement();

        m.setListingId(listingId);
        m.setExchangeId(exchangeId);
        m.setType(type);
        m.setQuantity(quantity);

        return m;
    }
}