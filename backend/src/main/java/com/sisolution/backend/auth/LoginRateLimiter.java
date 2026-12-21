package com.sisolution.backend.auth;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.HexFormat;
import java.util.List;

/**
 * Process-local limit. Multi-instance deployments should use a shared rate-limit store.
 * At capacity, existing buckets remain enforced while new buckets are not recorded;
 * this avoids turning map saturation into a global login outage.
 */
@Component
public class LoginRateLimiter {
    private static final int MAX_ATTEMPTS = 5;
    private static final int MAX_KEYS = 20_000;
    private static final Duration WINDOW = Duration.ofMinutes(15);
    private final Map<String, Window> attempts = new HashMap<>();
    private final int maxKeys;

    public LoginRateLimiter() { this(MAX_KEYS); }

    LoginRateLimiter(int maxKeys) { this.maxKeys = maxKeys; }

    public synchronized void check(String identifier, String remoteAddress) {
        Instant now = Instant.now();
        attempts.entrySet().removeIf(entry -> entry.getValue().expiresAt().isBefore(now));
        for (String key : keys(identifier, remoteAddress)) {
            Window current = attempts.get(key);
            if (current != null && current.count() >= MAX_ATTEMPTS) throw limited();
        }
    }

    public synchronized void recordFailure(String identifier, String remoteAddress) {
        Instant now = Instant.now();
        attempts.entrySet().removeIf(entry -> entry.getValue().expiresAt().isBefore(now));
        for (String key : keys(identifier, remoteAddress)) {
            Window current = attempts.get(key);
            if (current == null || current.expiresAt().isBefore(now)) {
                if (attempts.size() >= maxKeys) continue;
                current = new Window(0, now.plus(WINDOW));
            }
            attempts.put(key, new Window(current.count() + 1, current.expiresAt()));
        }
    }

    public synchronized void recordSuccess(String identifier, String remoteAddress) {
        attempts.remove(identifierKey(identifier));
        attempts.remove(addressKey(remoteAddress));
    }

    private static List<String> keys(String identifier, String remoteAddress) {
        return List.of(identifierKey(identifier), addressKey(remoteAddress));
    }

    private static String addressKey(String remoteAddress) { return digest("address\n" + remoteAddress); }

    private static String identifierKey(String identifier) {
        return digest("identifier\n" + identifier.trim().toLowerCase(java.util.Locale.ROOT));
    }

    private static AuthException limited() { return new AuthException(HttpStatus.TOO_MANY_REQUESTS, "LOGIN_RATE_LIMITED", "Too many login attempts. Try again later."); }
    private static String digest(String value) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))); }
        catch (Exception ex) { throw new IllegalStateException("SHA-256 unavailable", ex); }
    }
    private record Window(int count, Instant expiresAt) {}
}
