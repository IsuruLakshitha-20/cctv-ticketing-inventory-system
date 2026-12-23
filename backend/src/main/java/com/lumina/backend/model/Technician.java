package com.lumina.backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "technicians")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Technician {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userId;

    @Column(nullable = false, unique = true)
    private String employeeId;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    private String phone;
    private String specialization;
    private String nicNumber;

    @Builder.Default
    private String status = "AVAILABLE";

    @Builder.Default
    private Integer activeJobsCount = 0;

    @Builder.Default
    private Integer completedJobsCount = 0;

    @Builder.Default
    private Double averageRating = 5.0;
}
