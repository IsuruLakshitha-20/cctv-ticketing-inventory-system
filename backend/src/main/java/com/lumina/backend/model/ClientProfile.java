package com.lumina.backend.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "clients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userId;

    @Column(nullable = false, unique = true)
    private String clientCode;

    @Column(nullable = false)
    private String fullName;

    private String companyName;

    @Builder.Default
    private String clientType = "BUSINESS";

    @Column(nullable = false, unique = true)
    private String email;

    private String phone;
    private String address;

    @Builder.Default
    private String status = "ACTIVE";

    @Builder.Default
    private LocalDate registeredDate = LocalDate.now();

    @Builder.Default
    private Integer registeredAssetsCount = 0;

    @Builder.Default
    private Integer activeTicketsCount = 0;
}
