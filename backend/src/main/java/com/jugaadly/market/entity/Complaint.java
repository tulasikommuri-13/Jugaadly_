package com.jugaadly.market.entity;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="complaints") @Getter @Setter @NoArgsConstructor
public class Complaint {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="ticket_id",nullable=false,unique=true,length=32) private String ticketId;
 @Column(name="reporter_id",nullable=false) private Long reporterId;
 @Column(name="reported_user_id") private Long reportedUserId;
 @Column(name="listing_id") private Long listingId;
 @Column(name="exchange_id") private Long exchangeId;
 @Column(nullable=false,length=80) private String reason;
 @Column(nullable=false,columnDefinition="TEXT") private String description;
 @Column(name="evidence_public_id",length=512) private String evidencePublicId;
 @Column(name="evidence_resource_type",length=30) private String evidenceResourceType;
 @Column(nullable=false,length=30) private String status="PENDING";
 @Column(name="admin_id") private Long adminId;
 @Column(name="admin_reason",columnDefinition="TEXT") private String adminReason;
 @Column(name="resolution_remarks",columnDefinition="TEXT") private String resolutionRemarks;
 @CreationTimestamp @Column(name="created_at",updatable=false) private LocalDateTime createdAt;
 @Column(name="updated_at") private LocalDateTime updatedAt;
 @Column(name="resolved_at") private LocalDateTime resolvedAt;
}
