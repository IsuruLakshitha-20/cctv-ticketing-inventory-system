package com.sisolution.backend.auth;

import com.sisolution.backend.user.AppUser;
import com.sisolution.backend.user.AppUserRepository;
import com.sisolution.backend.user.AppRole;
import com.sisolution.backend.user.UserIdentifierNormalizer;
import com.sisolution.backend.config.CookieSettings;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Cookie;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.web.csrf.CsrfToken;
import java.time.Duration;
import java.util.UUID;

import static com.sisolution.backend.auth.AuthDtos.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final JwtService jwtService;
    private final LoginRateLimiter loginRateLimiter;
    private final AppUserRepository users;
    private final String cookieName;
    private final long refreshTtl;
    private final CookieSettings cookieSettings;

    public AuthController(AuthService authService, JwtService jwtService, LoginRateLimiter loginRateLimiter, AppUserRepository users,
                          @Value("${app.security.refresh-cookie-name}") String cookieName,
                          @Value("${app.security.refresh-token-ttl-seconds}") long refreshTtl,
                          CookieSettings cookieSettings) {
        this.authService = authService; this.jwtService = jwtService; this.loginRateLimiter = loginRateLimiter;
        this.users = users; this.cookieName = cookieName; this.refreshTtl = refreshTtl; this.cookieSettings = cookieSettings;
    }

    @GetMapping("/csrf")
    public ResponseEntity<Void> csrf(CsrfToken token) {
        token.getToken(); // Resolve the deferred token so Spring writes the XSRF-TOKEN cookie.
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        String identifier = UserIdentifierNormalizer.normalize(request.identifier());
        String remoteAddress = servletRequest.getRemoteAddr();
        loginRateLimiter.check(identifier, remoteAddress);
        AuthService.LoginResult result;
        try {
            result = authService.login(identifier, request.password());
            loginRateLimiter.recordSuccess(identifier, remoteAddress);
        } catch (AuthException exception) {
            if ("INVALID_CREDENTIALS".equals(exception.getCode())) loginRateLimiter.recordFailure(identifier, remoteAddress);
            throw exception;
        }
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie(result.refreshToken()).build().toString())
                .body(response(result));
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        AppUser user = users.findByIdAndEnabledTrue(UUID.fromString(jwt.getSubject()))
                .orElseThrow(() -> new AuthException(org.springframework.http.HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED", "Authentication is required."));
        return userResponse(user);
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(HttpServletRequest request) {
        String token = refreshCookie(request);
        AuthService.LoginResult result = authService.refresh(token);
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie(result.refreshToken()).build().toString()).body(response(result));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        String token = refreshCookie(request);
        authService.logout(token);
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie("").maxAge(Duration.ZERO).build().toString()).build();
    }

    private ResponseCookie.ResponseCookieBuilder cookie(String value) {
        return ResponseCookie.from(cookieName, value).httpOnly(true).secure(cookieSettings.isSecure()).sameSite(cookieSettings.sameSite())
                .path("/api/auth").maxAge(Duration.ofSeconds(refreshTtl));
    }
    private String refreshCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        for (Cookie cookie : cookies) if (cookieName.equals(cookie.getName())) return cookie.getValue();
        return null;
    }
    private TokenResponse response(AuthService.LoginResult result) { return new TokenResponse(result.accessToken(), "Bearer", jwtService.getTtl(), userResponse(result.user())); }
    private UserResponse userResponse(AppUser user) {
        java.util.List<String> roles = user.getRoles().stream().map(r -> AppRole.fromDatabaseName(r.getName()).authority()).sorted().toList();
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getFullName(), roles);
    }
}
