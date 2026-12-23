package com.sisolution.backend.auth;

import com.sisolution.backend.user.AppUser;
import com.sisolution.backend.user.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import java.time.Instant;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class AuthPersistenceTests {
    @Autowired AppUserRepository users;
    @Autowired RefreshTokenRepository refreshTokens;
    @Autowired AuthService authService;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired JdbcTemplate jdbc;

    @Test void databaseRejectsCaseInsensitiveDuplicateEmailAndUsername() {
        String suffix = UUID.randomUUID().toString();
        users.saveAndFlush(new AppUser("User" + suffix, "person" + suffix + "@example.com", passwordEncoder.encode("test-password"), "Person"));
        String username = "User" + suffix;
        String email = "person" + suffix + "@example.com";
        assertThrows(DataIntegrityViolationException.class, () -> jdbc.update(
                "INSERT INTO users (id, username, email, username_normalized, email_normalized, password_hash, full_name, enabled) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                UUID.randomUUID(), "Other" + suffix, email.toUpperCase(java.util.Locale.ROOT), "other" + suffix,
                email, "test-hash", "Other", true));
        assertThrows(DataIntegrityViolationException.class, () -> jdbc.update(
                "INSERT INTO users (id, username, email, username_normalized, email_normalized, password_hash, full_name, enabled) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                UUID.randomUUID(), username.toUpperCase(java.util.Locale.ROOT), "other" + suffix + "@example.com",
                username.toLowerCase(java.util.Locale.ROOT), "other" + suffix + "@example.com", "test-hash", "Other", true));
    }

    @Test void replayedRotatedTokenRevokesAllActiveTokensInItsFamily() {
        AppUser user = users.saveAndFlush(new AppUser("family" + UUID.randomUUID(), UUID.randomUUID() + "@example.com",
                passwordEncoder.encode("test-password"), "Family Test"));
        String raw = "known-test-refresh-" + UUID.randomUUID();
        UUID familyId = UUID.randomUUID();
        refreshTokens.saveAndFlush(new RefreshToken(user, familyId, AuthService.hash(raw), Instant.now().plusSeconds(3600)));

        AuthService.LoginResult rotated = authService.refresh(raw);
        assertEquals(1, refreshTokens.countByFamilyIdAndRevokedAtIsNull(familyId));
        assertEquals("INVALID_REFRESH_TOKEN", assertThrows(AuthException.class, () -> authService.refresh(raw)).getCode());
        assertEquals(0, refreshTokens.countByFamilyIdAndRevokedAtIsNull(familyId));
        assertNotNull(rotated.refreshToken());
    }

    @Test void concurrentRefreshAndLogoutLeaveNoActiveTokenInFamily() throws Exception {
        AppUser user = users.saveAndFlush(new AppUser("race" + UUID.randomUUID(), UUID.randomUUID() + "@example.com",
                passwordEncoder.encode("test-password"), "Race Test"));
        String raw = "race-refresh-" + UUID.randomUUID();
        UUID familyId = UUID.randomUUID();
        refreshTokens.saveAndFlush(new RefreshToken(user, familyId, AuthService.hash(raw), Instant.now().plusSeconds(3600)));
        java.util.concurrent.CountDownLatch start = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newFixedThreadPool(2);
        try {
            var refresh = executor.submit(() -> { start.await(); try { authService.refresh(raw); } catch (AuthException ignored) {} return null; });
            var logout = executor.submit(() -> { start.await(); authService.logout(raw); return null; });
            start.countDown(); refresh.get(); logout.get();
        } finally {
            executor.shutdownNow();
        }
        assertEquals(0, refreshTokens.countByFamilyIdAndRevokedAtIsNull(familyId));
    }
}
