package com.sisolution.backend.auth;

import com.sisolution.backend.user.AppUser;
import com.sisolution.backend.user.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import jakarta.persistence.EntityManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.mock.env.MockEnvironment;
import java.time.Instant;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class AuthServiceTests {
    private AppUserRepository users;
    private RefreshTokenRepository tokens;
    private BCryptPasswordEncoder encoder;
    private AppUser user;
    private AuthService service;

    @BeforeEach void setUp() {
        users = mock(AppUserRepository.class); tokens = mock(RefreshTokenRepository.class);
        encoder = spy(new BCryptPasswordEncoder());
        user = new AppUser("alice", "alice@example.com", encoder.encode("correct horse battery"), "Alice Example");
        MockEnvironment testEnvironment = new MockEnvironment();
        testEnvironment.setActiveProfiles("test");
        service = new AuthService(users, tokens, encoder,
                new JwtService("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=", "https://test-issuer.example", "test-audience", 900, testEnvironment),
                mock(EntityManager.class), 1200);
    }

    @Test void successfulLoginReturnsAccessAndRefreshTokens() {
        when(users.findByEmailNormalizedOrUsernameNormalized("alice@example.com", "alice@example.com")).thenReturn(Optional.of(user));
        AuthService.LoginResult result = service.login("alice@example.com", "correct horse battery");
        assertNotNull(result.accessToken()); assertNotNull(result.refreshToken()); assertSame(user, result.user());
        verify(tokens).save(any(RefreshToken.class));
    }

    @Test void loginNormalizesEmailAndUsernameBeforeDatabaseLookup() {
        when(users.findByEmailNormalizedOrUsernameNormalized("alice@example.com", "alice@example.com"))
                .thenReturn(Optional.of(user));
        when(users.findByEmailNormalizedOrUsernameNormalized("alice", "alice"))
                .thenReturn(Optional.of(user));

        service.login("  ALICE@EXAMPLE.COM  ", "correct horse battery");
        service.login(" Alice ", "correct horse battery");

        verify(users).findByEmailNormalizedOrUsernameNormalized("alice@example.com", "alice@example.com");
        verify(users).findByEmailNormalizedOrUsernameNormalized("alice", "alice");
    }

    @Test void incorrectPasswordIsRejected() {
        when(users.findByEmailNormalizedOrUsernameNormalized("alice", "alice")).thenReturn(Optional.of(user));
        AuthException exception = assertThrows(AuthException.class, () -> service.login("alice", "wrong"));
        assertEquals("INVALID_CREDENTIALS", exception.getCode());
        assertEquals(org.springframework.http.HttpStatus.UNAUTHORIZED, exception.getStatus());
    }

    @Test void unknownUserIsRejected() {
        when(users.findByEmailNormalizedOrUsernameNormalized("missing", "missing")).thenReturn(Optional.empty());
        AuthException exception = assertThrows(AuthException.class, () -> service.login("missing", "anything"));
        assertEquals("INVALID_CREDENTIALS", exception.getCode());
        assertEquals(org.springframework.http.HttpStatus.UNAUTHORIZED, exception.getStatus());
        org.mockito.ArgumentCaptor<String> hash = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(encoder).matches(org.mockito.ArgumentMatchers.eq("dummy-password"), hash.capture());
        assertNotEquals(user.getPasswordHash(), hash.getValue());
    }

    @Test void oversizedBcryptPasswordIsRejectedWithoutEncoderError() {
        when(users.findByEmailNormalizedOrUsernameNormalized("alice", "alice")).thenReturn(Optional.of(user));
        assertEquals("INVALID_CREDENTIALS", assertThrows(AuthException.class,
                () -> service.login("alice", "a".repeat(73))).getCode());
    }

    @Test void storedBcryptHashVerifiesOnlyOriginalPassword() {
        assertTrue(encoder.matches("correct horse battery", user.getPasswordHash()));
        assertFalse(encoder.matches("different", user.getPasswordHash()));
    }

    @Test void refreshRotationRevokesOldTokenAndCreatesNewToken() {
        String raw = "old-refresh-token";
        RefreshToken old = new RefreshToken(user, java.util.UUID.randomUUID(), AuthService.hash(raw), Instant.now().plusSeconds(1000));
        when(tokens.findByTokenHash(AuthService.hash(raw))).thenReturn(Optional.of(old));
        when(users.findByIdForUpdate(user.getId())).thenReturn(Optional.of(user));
        when(tokens.findByTokenHashForUpdate(anyString())).thenReturn(Optional.of(old));
        AuthService.LoginResult result = service.refresh(raw);
        assertNotEquals(raw, result.refreshToken()); assertNotNull(result.accessToken()); assertNotNull(old.getRevokedAt());
        org.mockito.ArgumentCaptor<RefreshToken> captor = org.mockito.ArgumentCaptor.forClass(RefreshToken.class);
        verify(tokens).save(captor.capture());
        assertEquals(old.getFamilyId(), captor.getValue().getFamilyId());
    }

    @Test void reusedRefreshTokenIsRejected() {
        String raw = "already-rotated";
        RefreshToken old = new RefreshToken(user, java.util.UUID.randomUUID(), AuthService.hash(raw), Instant.now().plusSeconds(1000)); old.revoke();
        when(tokens.findByTokenHash(AuthService.hash(raw))).thenReturn(Optional.of(old));
        when(users.findByIdForUpdate(user.getId())).thenReturn(Optional.of(user));
        when(tokens.findByTokenHashForUpdate(anyString())).thenReturn(Optional.of(old));
        assertEquals("INVALID_REFRESH_TOKEN", assertThrows(AuthException.class, () -> service.refresh(raw)).getCode());
        verify(tokens).revokeActiveFamily(eq(old.getFamilyId()), any(Instant.class));
        verify(tokens, never()).save(any(RefreshToken.class));
    }

    @Test void logoutRevokesRefreshToken() {
        String raw = "logout-token";
        RefreshToken token = new RefreshToken(user, java.util.UUID.randomUUID(), AuthService.hash(raw), Instant.now().plusSeconds(1000));
        when(tokens.findByTokenHash(AuthService.hash(raw))).thenReturn(Optional.of(token));
        when(users.findByIdForUpdate(user.getId())).thenReturn(Optional.of(user));
        when(tokens.findByTokenHashForUpdate(AuthService.hash(raw))).thenReturn(Optional.of(token));
        service.logout(raw);
        verify(tokens).revokeActiveFamily(eq(token.getFamilyId()), any(Instant.class));
    }
}
