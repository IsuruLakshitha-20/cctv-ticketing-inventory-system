package com.sisolution.backend.auth;

import com.sisolution.backend.config.SecurityConfig;
import com.sisolution.backend.user.AppUser;
import com.sisolution.backend.user.Role;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.mock.env.MockEnvironment;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.security.SecureRandom;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTests {
    private static final String KEY = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=";

    @Test void issuedJwtHasExpectedIssuerAudienceSubjectAndRoles() {
        AppUser user = new AppUser("alice", "alice@example.com", "hash", "Alice"); user.addRole(new Role("CLIENT"));
        String token = new JwtService(KEY, "https://issuer-test.example", "aud-test", 900, testEnvironment()).issue(user);
        Jwt decoded = decoder("https://issuer-test.example", "aud-test").decode(token);
        assertEquals(user.getId().toString(), decoded.getSubject());
        assertEquals(List.of("aud-test"), decoded.getAudience());
        assertEquals(List.of("CLIENT"), decoded.getClaimAsStringList("roles"));
        assertEquals("https://issuer-test.example", decoded.getIssuer().toString());
    }

    @Test void expiredJwtIsRejected() {
        String token = encode(JwtClaimsSet.builder().issuer("https://issuer-test.example").audience(List.of("aud-test"))
                .subject("user-id").issuedAt(Instant.now().minusSeconds(1200)).expiresAt(Instant.now().minusSeconds(600)).build());
        assertThrows(JwtException.class, () -> decoder("https://issuer-test.example", "aud-test").decode(token));
    }

    @Test void invalidJwtIsRejected() {
        assertThrows(JwtException.class, () -> decoder("https://issuer-test.example", "aud-test").decode("not.a.valid.jwt"));
    }

    @Test void shortJwtSecretIsRejected() {
        String shortKey = Base64.getEncoder().encodeToString(new byte[16]);
        assertThrows(IllegalStateException.class,
                () -> new JwtService(shortKey, "https://issuer-test.example", "aud-test", 900, testEnvironment()));
    }

    @Test void knownTestSecretIsRejectedInProductionProfile() {
        MockEnvironment production = new MockEnvironment();
        production.setActiveProfiles("prod");
        assertThrows(IllegalStateException.class,
                () -> new JwtService(KEY, "https://issuer-test.example", "aud-test", 900, production));
    }

    @Test void randomProductionSecretIsAcceptedWithoutTextPatternRestrictions() {
        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);
        MockEnvironment production = new MockEnvironment();
        production.setActiveProfiles("prod");
        assertDoesNotThrow(() -> new JwtService(Base64.getEncoder().encodeToString(key),
                "https://issuer-test.example", "aud-test", 900, production));
    }

    private org.springframework.security.oauth2.jwt.JwtDecoder decoder(String issuer, String audience) {
        return new SecurityConfig().jwtDecoder(KEY, issuer, audience);
    }
    private MockEnvironment testEnvironment() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("test");
        return environment;
    }
    private String encode(JwtClaimsSet claims) {
        byte[] key = Base64.getDecoder().decode(KEY);
        NimbusJwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(new SecretKeySpec(key, "HmacSHA256")));
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }
}
