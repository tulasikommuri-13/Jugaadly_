package com.jugaadly.market.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name="reviews", uniqueConstraints=@UniqueConstraint(columnNames={"exchange_id","reviewer_id"}))
@Getter @Setter @NoArgsConstructor
public class Review {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="exchange_id",nullable=false)
    private Long exchangeId;
    @Column(name="reviewer_id",nullable=false)
    private Long reviewerId;
    @Column(name="reviewee_id",nullable=false)
    private Long revieweeId;
    @Column(nullable=false)
    private Integer rating;
    @Column(columnDefinition="TEXT")
    private String feedback;
    @CreationTimestamp
    @Column(name="created_at",updatable=false)
    private LocalDateTime createdAt;
}
