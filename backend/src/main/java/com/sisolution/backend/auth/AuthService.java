package com.sisolution.backend.auth;

import com.sisolution.backend.user.AppUser;
import com.sisolution.backend.user.AppUserRepository;
import com.sisolution.backend.user.UserIdentifierNormalizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class AuthService {
    private final AppUserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EntityManager entityManager;
    private final long refreshTtl;
    private final String dummyPasswordHash;
    private final SecureRandom random = new SecureRandom();

    public AuthService(AppUserRepository users, RefreshTokenRepository refreshTokens, PasswordEncoder passwordEncoder,
                       JwtService jwtService, EntityManager entityManager,
                       @Value("${app.security.refresh-token-ttl-seconds}") long refreshTtl) {
        this.users = users; this.refreshTokens = refreshTokens; this.passwordEncoder = passwordEncoder; this.jwtService = jwtService; this.refreshTtl = refreshTtl;
        this.entityManager = entityManager;
        if (refreshTtl <= 0) throw new IllegalStateException("REFRESH_TOKEN_TTL_SECONDS must be positive");
        this.dummyPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString() + UUID.randomUUID());
    }

    @Transactional
    public LoginResult login(String identifier, String password) {
        String normalizedIdentifier = UserIdentifierNormalizer.normalize(identifier);
        AppUser user = users.findByEmailNormalizedOrUsernameNormalized(normalizedIdentifier, normalizedIdentifier).orElse(null);
        boolean bcryptLengthValid = password.getBytes(StandardCharsets.UTF_8).length <= 72;
        if (user == null || !user.isEnabled() || !bcryptLengthValid) {
            passwordEncoder.matches("dummy-password", dummyPasswordHash);
            throw invalidCredentials();
        }
        if (!passwordEncoder.matches(password, user.getPasswordHash())) throw invalidCredentials();
        return createSession(user);
    }

    @Transactional(noRollbackFor = RefreshTokenReuseException.class)
    public LoginResult refresh(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) throw unauthorized();
        RefreshToken old = lockRefreshToken(rawToken);
        if (old.getRevokedAt() != null) {
            refreshTokens.revokeActiveFamily(old.getFamilyId(), Instant.now());
            throw new RefreshTokenReuseException();
        }
        if (!old.getExpiresAt().isAfter(Instant.now()) || !old.getUser().isEnabled()) throw unauthorized();
        old.revoke();
        return createSession(old.getUser(), old.getFamilyId());
    }

    @Transactional
    public void logout(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) return;
        refreshTokens.findByTokenHash(hash(rawToken)).ifPresent(lookup -> {
            users.findByIdForUpdate(lookup.getUser().getId()).ifPresent(lockedUser ->
                    refreshTokens.findByTokenHashForUpdate(hash(rawToken)).ifPresent(token -> {
                        entityManager.refresh(token, LockModeType.PESSIMISTIC_WRITE);
                        refreshTokens.revokeActiveFamily(token.getFamilyId(), Instant.now());
                    }));
        });
    }

    private LoginResult createSession(AppUser user) { return createSession(user, UUID.randomUUID()); }

    private RefreshToken lockRefreshToken(String rawToken) {
        String tokenHash = hash(rawToken);
        RefreshToken lookup = refreshTokens.findByTokenHash(tokenHash).orElseThrow(AuthService::unauthorized);
        users.findByIdForUpdate(lookup.getUser().getId()).orElseThrow(AuthService::unauthorized);
        RefreshToken token = refreshTokens.findByTokenHashForUpdate(tokenHash).orElseThrow(AuthService::unauthorized);
        entityManager.refresh(token, LockModeType.PESSIMISTIC_WRITE);
        return token;
    }

    private LoginResult createSession(AppUser user, UUID familyId) {
        byte[] bytes = new byte[48]; random.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        refreshTokens.save(new RefreshToken(user, familyId, hash(raw), Instant.now().plusSeconds(refreshTtl)));
        return new LoginResult(jwtService.issue(user), raw, user);
    }

    static String hash(String token) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8))); }
        catch (Exception ex) { throw new IllegalStateException("SHA-256 unavailable", ex); }
    }
    private static AuthException unauthorized() { return new AuthException(HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN", "Refresh token is invalid or expired."); }
    private static AuthException invalidCredentials() { return new AuthException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Invalid identifier or password."); }
    public record LoginResult(String accessToken, String refreshToken, AppUser user) {}
}
