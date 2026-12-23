package com.lumina.backend.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "service_tickets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String ticketNumber;

    @Column(nullable = false)
    private String subject;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketStatus status;

    private String serviceType;
    private String clientId;
    private String clientName;
    private String clientCompany;
    private String clientPhone;
    private String clientAddress;

    private String productId;
    private String productName;
    private String productModel;

    private String assignedTechnicianId;
    private String assignedTechnicianName;
    private String assignedTechnicianPhone;

    private String scheduledDate;
    private String scheduledTime;

    @Column(columnDefinition = "TEXT")
    private String resolutionNotes;

    private Integer rating;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
}
