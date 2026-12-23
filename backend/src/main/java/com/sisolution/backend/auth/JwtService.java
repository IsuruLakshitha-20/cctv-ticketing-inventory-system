package com.sisolution.backend.auth;

import com.sisolution.backend.user.AppUser;
import com.sisolution.backend.user.AppRole;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.net.URI;
import java.net.URL;
import java.net.MalformedURLException;
import java.util.Base64;
import java.util.List;
import java.security.MessageDigest;

@Service
public class JwtService {
    private static final byte[] KNOWN_TEST_SECRET = new byte[32];
    private final JwtEncoder encoder;
    private final URL issuer;
    private final String audience;
    private final long ttl;

    public JwtService(@Value("${app.security.jwt.secret-base64}") String secretBase64,
                      @Value("${app.security.jwt.issuer}") String issuer,
                      @Value("${app.security.jwt.audience}") String audience,
                      @Value("${app.security.jwt.access-token-ttl-seconds}") long ttl,
                      Environment environment) {
        byte[] keyBytes;
        try { keyBytes = Base64.getDecoder().decode(secretBase64); }
        catch (IllegalArgumentException ex) { throw new IllegalStateException("JWT_SECRET_BASE64 must be valid Base64", ex); }
        if (keyBytes.length < 32) throw new IllegalStateException("JWT_SECRET_BASE64 must decode to at least 32 bytes");
        boolean productionLike = environment.acceptsProfiles(Profiles.of("prod", "production"))
                || !environment.acceptsProfiles(Profiles.of("local", "test"));
        if (productionLike && MessageDigest.isEqual(keyBytes, KNOWN_TEST_SECRET))
            throw new IllegalStateException("JWT_SECRET_BASE64 must not use the known test secret in production-like profiles");
        if (ttl < 600 || ttl > 900) throw new IllegalStateException("JWT_ACCESS_TTL_SECONDS must be between 600 and 900");
        try {
            URI issuerUri = URI.create(issuer);
            if (!issuerUri.isAbsolute()) throw new IllegalArgumentException("JWT_ISSUER must be an absolute URL");
            this.issuer = issuerUri.toURL();
        } catch (IllegalArgumentException | MalformedURLException ex) {
            throw new IllegalStateException("JWT_ISSUER must be a valid absolute URL", ex);
        }
        this.encoder = new NimbusJwtEncoder(new com.nimbusds.jose.jwk.source.ImmutableSecret<>(new SecretKeySpec(keyBytes, "HmacSHA256")));
        this.audience = audience; this.ttl = ttl;
    }

    public String issue(AppUser user) {
        Instant now = Instant.now();
        List<String> roles = user.getRoles().stream().map(r -> AppRole.fromDatabaseName(r.getName()).name()).sorted().toList();
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer(issuer.toExternalForm()).audience(List.of(audience)).subject(user.getId().toString())
                .issuedAt(now).expiresAt(now.plusSeconds(ttl)).claim("roles", roles).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }
    public long getTtl() { return ttl; }
}
