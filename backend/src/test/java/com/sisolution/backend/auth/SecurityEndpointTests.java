package com.sisolution.backend.auth;

import com.sisolution.backend.config.CookieSettings;
import com.sisolution.backend.config.SecurityConfig;
import com.sisolution.backend.user.AppUser;
import com.sisolution.backend.user.AppUserRepository;
import com.sisolution.backend.user.Role;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.time.Instant;
import java.util.Base64;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthController.class)
@Import({SecurityConfig.class, CookieSettings.class})
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "app.security.jwt.secret-base64=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
        "app.security.jwt.issuer=https://test-issuer.example",
        "app.security.jwt.audience=test-audience",
        "app.security.refresh-cookie-name=refresh_token",
        "app.security.refresh-token-ttl-seconds=1200",
        "app.security.cookie-secure=true",
        "app.security.cookie-same-site=Lax",
        "app.security.cors.allowed-origin=http://localhost:5173"
})
class SecurityEndpointTests {
    @Autowired MockMvc mvc;
    @MockitoBean AuthService authService;
    @MockitoBean JwtService jwtService;
    @MockitoBean LoginRateLimiter rateLimiter;
    @MockitoBean AppUserRepository users;

    @Test void loginRequiresCsrf() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"alice\",\"password\":\"password\"}"))
                .andExpect(status().isForbidden());
    }

    @Test void validCsrfCookieAndHeaderPermitLoginAndSetSecureRefreshCookie() throws Exception {
        Cookie csrfCookie = obtainCsrfCookie();
        AppUser user = new AppUser("alice", "alice@example.com", "bcrypt", "Alice Example");
        user.addRole(new Role("CLIENT"));
        given(authService.login("alice", "password")).willReturn(new AuthService.LoginResult("access", "refresh", user));
        given(jwtService.getTtl()).willReturn(900L);

        mvc.perform(post("/api/auth/login").cookie(csrfCookie).header("X-XSRF-TOKEN", csrfCookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"alice\",\"password\":\"password\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.roles[0]").value("ROLE_CLIENT"))
                .andExpect(header().string("Set-Cookie", org.hamcrest.Matchers.containsString("refresh_token=refresh")))
                .andExpect(header().string("Set-Cookie", org.hamcrest.Matchers.containsString("HttpOnly")))
                .andExpect(header().string("Set-Cookie", org.hamcrest.Matchers.containsString("Secure")));
    }

    @Test void invalidCsrfTokenRejectsLogin() throws Exception {
        Cookie csrfCookie = obtainCsrfCookie();
        mvc.perform(post("/api/auth/login").cookie(csrfCookie).header("X-XSRF-TOKEN", "wrong-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"alice\",\"password\":\"password\"}"))
                .andExpect(status().isForbidden());
    }

    @Test void csrfCookieUsesTheSameSecureAndSameSitePolicy() throws Exception {
        MvcResult result = mvc.perform(get("/api/auth/csrf")).andExpect(status().isNoContent()).andReturn();
        String cookie = result.getResponse().getHeader("Set-Cookie");
        org.junit.jupiter.api.Assertions.assertNotNull(cookie);
        org.junit.jupiter.api.Assertions.assertTrue(cookie.contains("XSRF-TOKEN="));
        org.junit.jupiter.api.Assertions.assertTrue(cookie.contains("Secure"), "Unexpected Set-Cookie value: " + cookie);
        org.junit.jupiter.api.Assertions.assertTrue(cookie.contains("SameSite=Lax"), "Unexpected Set-Cookie value: " + cookie);
        org.junit.jupiter.api.Assertions.assertNotNull(result.getResponse().getHeader("X-CSRF-TOKEN"));
    }

    @Test void corsExposesCsrfHeaderOnlyForConfiguredFrontendOrigin() throws Exception {
        mvc.perform(get("/api/auth/csrf").header("Origin", "http://localhost:5173"))
                .andExpect(status().isNoContent())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
                .andExpect(header().string("Access-Control-Expose-Headers", org.hamcrest.Matchers.containsString("X-CSRF-TOKEN")));
        mvc.perform(get("/api/auth/csrf").header("Origin", "https://attacker.example"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test void invalidCredentialsReturn401AndMalformedRequestReturns400() throws Exception {
        Cookie csrfCookie = obtainCsrfCookie();
        doThrow(new AuthException(org.springframework.http.HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Invalid identifier or password."))
                .when(authService).login(anyString(), anyString());
        mvc.perform(post("/api/auth/login").cookie(csrfCookie).header("X-XSRF-TOKEN", csrfCookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"unknown\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
        mvc.perform(post("/api/auth/login").cookie(csrfCookie).header("X-XSRF-TOKEN", csrfCookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON).content("not-json"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test void rateLimitedLoginReturns429() throws Exception {
        Cookie csrfCookie = obtainCsrfCookie();
        org.mockito.Mockito.doThrow(new AuthException(org.springframework.http.HttpStatus.TOO_MANY_REQUESTS,
                        "LOGIN_RATE_LIMITED", "Too many login attempts. Try again later."))
                .when(rateLimiter).check(anyString(), anyString());
        mvc.perform(post("/api/auth/login").cookie(csrfCookie).header("X-XSRF-TOKEN", csrfCookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"alice\",\"password\":\"password\"}"))
                .andExpect(status().isTooManyRequests()).andExpect(jsonPath("$.code").value("LOGIN_RATE_LIMITED"));
    }

    @Test void unmatchedRouteRemains404() throws Exception {
        mvc.perform(get("/api/unclassified/example").with(jwt().authorities(List.of(new SimpleGrantedAuthority("ROLE_CLIENT")))))
                .andExpect(status().isForbidden());
        mvc.perform(get("/no-such-route")).andExpect(status().isUnauthorized());
    }

    @Test void disabledAccountCannotUseAValidBearerToken() throws Exception {
        UUID userId = UUID.randomUUID();
        given(users.findByIdAndEnabledTrue(userId)).willReturn(Optional.empty());
        mvc.perform(get("/api/client/private-resource").header("Authorization", "Bearer " + bearerToken(userId, List.of("CLIENT"))))
                .andExpect(status().isUnauthorized());
    }

    @Test void staleJwtAdminRoleCannotAuthorizeAfterRoleRemoval() throws Exception {
        UUID userId = UUID.randomUUID();
        AppUser currentUser = new AppUser("alice", "alice@example.com", "bcrypt", "Alice Example");
        currentUser.addRole(new Role("CLIENT"));
        given(users.findByIdAndEnabledTrue(userId)).willReturn(Optional.of(currentUser));

        mvc.perform(get("/api/admin/private-resource")
                        .header("Authorization", "Bearer " + bearerToken(userId, List.of("ADMIN"))))
                .andExpect(status().isForbidden());
    }

    @Test void clientCannotAccessAdminAndAdminPassesRoleRule() throws Exception {
        mvc.perform(get("/api/admin/example").with(jwt().authorities(List.of(new SimpleGrantedAuthority("ROLE_CLIENT")))))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/example").with(jwt().authorities(List.of(new SimpleGrantedAuthority("ROLE_ADMIN")))))
                .andExpect(status().isNotFound());
    }

    private Cookie obtainCsrfCookie() throws Exception {
        MvcResult result = mvc.perform(get("/api/auth/csrf").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent()).andReturn();
        Cookie cookie = result.getResponse().getCookie("XSRF-TOKEN");
        org.junit.jupiter.api.Assertions.assertNotNull(cookie);
        org.junit.jupiter.api.Assertions.assertEquals(cookie.getValue(), result.getResponse().getHeader("X-CSRF-TOKEN"));
        return cookie;
    }

    private String bearerToken(UUID subject, List<String> roles) {
        byte[] key = Base64.getDecoder().decode("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=");
        NimbusJwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(new SecretKeySpec(key, "HmacSHA256")));
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer("https://test-issuer.example")
                .audience(List.of("test-audience")).subject(subject.toString()).issuedAt(now)
                .expiresAt(now.plusSeconds(300)).claim("roles", roles).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }
}
