package com.lumina.backend.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "product_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String requestNumber;

    @Column(nullable = false)
    private String requesterType;

    private String requesterId;
    private String requesterName;
    private String requesterPhone;
    private String relatedTicketNumber;

    @Column(nullable = false)
    private String status;

    private String reviewedBy;
    private LocalDateTime reviewedAt;

    @Column(columnDefinition = "TEXT")
    private String adminNotes;

    @Column(columnDefinition = "TEXT")
    private String requestedItemsJson;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
