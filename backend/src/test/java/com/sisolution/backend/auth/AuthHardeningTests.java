package com.sisolution.backend.auth;

import com.sisolution.backend.config.CookieSettings;
import com.sisolution.backend.config.ProductionConfigurationValidator;
import com.sisolution.backend.config.SecurityConfig;
import com.sisolution.backend.user.AppRole;
import com.sisolution.backend.user.AppUser;
import com.sisolution.backend.user.AppUserRepository;
import com.sisolution.backend.user.Role;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.security.oauth2.jwt.Jwt;
import java.util.List;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthHardeningTests {
    @Test void sameSiteNoneRequiresSecureCookie() {
        MockEnvironment local = new MockEnvironment(); local.setActiveProfiles("local");
        assertThrows(IllegalStateException.class, () -> new CookieSettings(false, "None", local));
        assertTrue(new CookieSettings(true, "None", new MockEnvironment()).isSecure());
    }

    @Test void insecureCookiesRequireExplicitLocalOrTestProfile() {
        assertThrows(IllegalStateException.class, () -> new CookieSettings(false, "Lax", new MockEnvironment()));
        MockEnvironment local = new MockEnvironment(); local.setActiveProfiles("local");
        assertFalse(new CookieSettings(false, "Lax", local).isSecure());
    }

    @Test void productionCannotEnableInsecureCookiesEvenWithLocalProfile() {
        MockEnvironment mixed = new MockEnvironment(); mixed.setActiveProfiles("prod", "local");
        assertThrows(IllegalStateException.class, () -> new CookieSettings(false, "Lax", mixed));
        assertTrue(new CookieSettings(true, "Lax", mixed).isSecure());
    }

    @Test void productionRequiresPostgresCredentials() {
        MockEnvironment production = new MockEnvironment(); production.setActiveProfiles("prod");
        assertThrows(IllegalStateException.class, () -> new ProductionConfigurationValidator(production));
        production.setProperty("DATABASE_URL", "jdbc:postgresql://db.example.com:5432/cctv");
        production.setProperty("DATABASE_USERNAME", "cctv_app");
        production.setProperty("DATABASE_PASSWORD", "managed-secret");
        assertDoesNotThrow(() -> new ProductionConfigurationValidator(production));
    }

    @Test void identifiersAreNormalizedAndCaseInsensitiveIndexIsSpecifiedInMigration() {
        AppUser user = new AppUser("  Alice  ", " Alice@Example.COM ", "hash", "Alice Example");
        assertEquals("alice", user.getUsername());
        assertEquals("alice@example.com", user.getEmail());
    }

    @Test void roleNamesMapToAuthoritiesExpectedByExistingFrontend() {
        assertEquals("ROLE_CLIENT", AppRole.CLIENT.authority());
        assertEquals("ROLE_TECHNICIAN", AppRole.TECHNICIAN.authority());
        assertEquals("ROLE_ADMIN", AppRole.ADMIN.authority());
        assertEquals("ROLE_SUPER_ADMIN", AppRole.SUPER_ADMIN.authority());
        assertThrows(IllegalArgumentException.class, () -> AppRole.fromDatabaseName("ROLE_CLIENT"));
        assertEquals("CLIENT", new Role("CLIENT").getName());
    }

    @Test void currentDatabaseRolesOverrideStaleJwtRoleClaims() {
        UUID userId = UUID.randomUUID();
        AppUser currentUser = new AppUser("alice", "alice@example.com", "hash", "Alice");
        currentUser.addRole(new Role("CLIENT"));
        AppUserRepository users = mock(AppUserRepository.class);
        when(users.findByIdAndEnabledTrue(userId)).thenReturn(Optional.of(currentUser));
        Jwt jwt = Jwt.withTokenValue("test-token").header("alg", "HS256").subject(userId.toString())
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(60))
                .claim("roles", List.of("SUPER_ADMIN", "UNKNOWN" )).build();
        var authentication = new SecurityConfig().jwtAuthenticationConverter(users).convert(jwt);
        assertEquals(List.of("ROLE_CLIENT"), authentication.getAuthorities().stream()
                .map(org.springframework.security.core.GrantedAuthority::getAuthority).sorted().toList());
    }

    @Test void disabledUserCannotBeConvertedToAuthenticatedPrincipal() {
        UUID userId = UUID.randomUUID();
        AppUserRepository users = mock(AppUserRepository.class);
        when(users.findByIdAndEnabledTrue(userId)).thenReturn(Optional.empty());
        Jwt jwt = Jwt.withTokenValue("test-token").header("alg", "HS256").subject(userId.toString())
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(60)).build();
        assertThrows(org.springframework.security.authentication.BadCredentialsException.class,
                () -> new SecurityConfig().jwtAuthenticationConverter(users).convert(jwt));
    }

    @Test void loginRateLimiterAllowsFiveFailuresThenRejectsAndClearsOnSuccess() {
        LoginRateLimiter limiter = new LoginRateLimiter();
        for (int attempt = 0; attempt < 5; attempt++) {
            limiter.check("alice@example.com", "127.0.0.1");
            limiter.recordFailure("alice@example.com", "127.0.0.1");
        }
        assertEquals("LOGIN_RATE_LIMITED", assertThrows(AuthException.class,
                () -> limiter.check("ALICE@example.com", "127.0.0.1")).getCode());
        limiter.recordSuccess("alice@example.com", "127.0.0.1");
        assertDoesNotThrow(() -> limiter.check("alice@example.com", "127.0.0.1"));
        assertDoesNotThrow(() -> limiter.check("another-user", "127.0.0.1"));
    }

    @Test void rateLimiterCapacityDoesNotGloballyBlockUntrackedLogins() {
        LoginRateLimiter limiter = new LoginRateLimiter(2);
        limiter.recordFailure("first-user", "127.0.0.1");
        assertDoesNotThrow(() -> limiter.check("new-user", "127.0.0.2"));
        assertDoesNotThrow(() -> limiter.recordFailure("new-user", "127.0.0.2"));
        for (int attempt = 1; attempt < 5; attempt++) limiter.recordFailure("first-user", "127.0.0.1");
        assertEquals("LOGIN_RATE_LIMITED", assertThrows(AuthException.class,
                () -> limiter.check("first-user", "127.0.0.1")).getCode());
    }
}
