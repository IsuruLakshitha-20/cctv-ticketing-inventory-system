package com.sisolution.backend.user;

import java.util.Locale;

/** Preserves the existing identifier rule: String.trim(), then Locale.ROOT lowercase. */
public final class UserIdentifierNormalizer {
    private UserIdentifierNormalizer() {}

    public static String normalize(String value) {
        return value == null ? null : value.trim().toLowerCase(Locale.ROOT);
    }
}
