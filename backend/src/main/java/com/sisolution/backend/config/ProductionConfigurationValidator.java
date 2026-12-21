package com.sisolution.backend.config;

import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Component;

@Component
public class ProductionConfigurationValidator {
    public ProductionConfigurationValidator(Environment environment) {
        if (!environment.acceptsProfiles(Profiles.of("prod", "production"))) return;

        requireNonBlank(environment.getProperty("DATABASE_URL"), "DATABASE_URL");
        requireNonBlank(environment.getProperty("DATABASE_USERNAME"), "DATABASE_USERNAME");
        requireNonBlank(environment.getProperty("DATABASE_PASSWORD"), "DATABASE_PASSWORD");
        if (!environment.getProperty("DATABASE_URL").startsWith("jdbc:postgresql://")) {
            throw new IllegalStateException("Production DATABASE_URL must use PostgreSQL");
        }
    }

    private static void requireNonBlank(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(name + " must be configured for production");
        }
    }
}
