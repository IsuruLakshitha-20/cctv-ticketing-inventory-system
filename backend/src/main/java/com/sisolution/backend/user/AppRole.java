package com.sisolution.backend.user;

import java.util.Arrays;

/** Canonical persisted role names and the authorities used by Spring Security. */
public enum AppRole {
    CLIENT, TECHNICIAN, ADMIN, SUPER_ADMIN;

    public String authority() { return "ROLE_" + name(); }
    public static boolean isKnown(String name) {
        return Arrays.stream(values()).anyMatch(role -> role.name().equals(name));
    }
    public static AppRole fromDatabaseName(String name) {
        return Arrays.stream(values()).filter(role -> role.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown role name"));
    }
}
