package com.lumina.backend.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "technician_reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TechnicianReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String reportNumber;

    private String ticketId;

    @Column(nullable = false)
    private String ticketNumber;

    private String technicianId;
    private String technicianName;
    private String clientName;

    private LocalDate serviceDate;

    @Column(columnDefinition = "TEXT")
    private String workDone;

    @Column(columnDefinition = "TEXT")
    private String findings;

    @Column(columnDefinition = "TEXT")
    private String partsUsedJson;

    @Builder.Default
    private String status = "PENDING_REVIEW";

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
