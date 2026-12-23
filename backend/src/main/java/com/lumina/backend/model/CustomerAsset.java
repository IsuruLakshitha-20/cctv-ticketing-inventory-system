package com.lumina.backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "customer_assets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerAsset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String clientId;

    @Column(nullable = false)
    private String name;

    private String model;
    private String brand;

    @Column(nullable = false, unique = true)
    private String serialNumber;

    private String category;
    private String installationDate;
    private String warrantyExpiryDate;

    @Builder.Default
    private Boolean isUnderWarranty = true;

    private String location;

    @Builder.Default
    private String status = "ACTIVE";
}
