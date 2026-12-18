package com.jugaadly.market.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "business_documents")
@Getter
@Setter
@NoArgsConstructor
public class BusinessDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "business_profile_id", nullable = false)
    private Long businessProfileId;

    @Column(name = "document_type", nullable = false, length = 50)
    private String documentType;

    @Column(name = "public_id", nullable = false, length = 512)
    private String publicId;

    @Column(name = "resource_type", nullable = false, length = 20)
    private String resourceType;

    @Column(name = "original_filename", nullable = false, length = 255)
    private String originalFilename;

    @CreationTimestamp
    @Column(name = "uploaded_at", updatable = false, nullable = false)
    private LocalDateTime uploadedAt;
}
