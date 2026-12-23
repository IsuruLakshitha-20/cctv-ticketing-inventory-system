package com.lumina.backend.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "system_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemSetting {

    @Id
    private Long id;

    @Builder.Default
    private Integer jwtExpiryHours = 24;

    @Builder.Default
    private String backupFrequency = "DAILY";

    @Builder.Default
    private Boolean emailAlerts = true;

    @Builder.Default
    private Integer lowStockThreshold = 5;

    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
}
