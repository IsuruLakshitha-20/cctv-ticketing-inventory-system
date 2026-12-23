package com.sisolution.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.DefaultCsrfToken;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Base64;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.core.convert.converter.Converter;
import com.sisolution.backend.user.AppRole;
import com.sisolution.backend.user.AppUser;
import com.sisolution.backend.user.AppUserRepository;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public JwtDecoder jwtDecoder(@Value("${app.security.jwt.secret-base64}") String secretBase64,
                          @Value("${app.security.jwt.issuer}") String issuer,
                          @Value("${app.security.jwt.audience}") String audience) {
        byte[] key = Base64.getDecoder().decode(secretBase64);
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(new javax.crypto.spec.SecretKeySpec(key, "HmacSHA256"))
                .macAlgorithm(MacAlgorithm.HS256).build();
        OAuth2TokenValidator<Jwt> issuerAndTime = JwtValidators.createDefaultWithIssuer(issuer);
        OAuth2TokenValidator<Jwt> audienceValidator = jwt -> jwt.getAudience().contains(audience)
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Required audience is missing", null));
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(issuerAndTime, audienceValidator));
        return decoder;
    }

    @Bean
    public Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter(AppUserRepository users) {
        return jwt -> {
            UUID userId;
            try {
                userId = UUID.fromString(jwt.getSubject());
            } catch (IllegalArgumentException | NullPointerException exception) {
                throw new BadCredentialsException("Invalid bearer token");
            }
            AppUser user = users.findByIdAndEnabledTrue(userId)
                    .orElseThrow(() -> new BadCredentialsException("Invalid bearer token"));
            List<GrantedAuthority> authorities = new ArrayList<>();
            for (var role : user.getRoles()) {
                String roleName = role.getName();
                if (AppRole.isKnown(roleName)) {
                    authorities.add(new SimpleGrantedAuthority(AppRole.fromDatabaseName(roleName).authority()));
                }
            }
            return new JwtAuthenticationToken(jwt, authorities);
        };
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, Converter<Jwt, AbstractAuthenticationToken> jwtConverter,
                                            CsrfTokenRepository csrfRepository) throws Exception {
        http.cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.csrfTokenRepository(csrfRepository)
                        .csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler()))
                .exceptionHandling(exceptions -> exceptions.accessDeniedHandler((request, response, exception) -> {
                    response.setStatus(403); response.setContentType("application/json");
                    if (exception instanceof CsrfException) {
                        response.getWriter().write("{\"code\":\"CSRF_REJECTED\",\"message\":\"A valid CSRF token is required.\"}");
                    } else {
                        response.getWriter().write("{\"code\":\"FORBIDDEN\",\"message\":\"You do not have permission to perform this action.\"}");
                    }
                }))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/refresh", "/api/auth/logout").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
                        .requestMatchers("/api/admin/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                        .requestMatchers("/api/super-admin/**").hasRole("SUPER_ADMIN")
                        .requestMatchers("/api/technician/**").hasAnyRole("TECHNICIAN", "ADMIN", "SUPER_ADMIN")
                        .requestMatchers("/api/client/**").hasAnyRole("CLIENT", "ADMIN", "SUPER_ADMIN")
                        .requestMatchers("/api/auth/**").denyAll()
                        .requestMatchers("/api/**").denyAll()
                        .anyRequest().denyAll())
                .oauth2ResourceServer(resource -> resource.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConverter))
                        .authenticationEntryPoint((request, response, exception) -> {
                            response.setStatus(401); response.setContentType("application/json");
                            response.getWriter().write("{\"code\":\"UNAUTHENTICATED\",\"message\":\"Authentication is required.\"}");
                        }));
        return http.build();
    }

    @Bean
    CsrfTokenRepository csrfTokenRepository(CookieSettings settings) {
        return new CsrfTokenRepository() {
            private static final String COOKIE_NAME = "XSRF-TOKEN";
            private static final String HEADER_NAME = "X-XSRF-TOKEN";
            private static final String PARAMETER_NAME = "_csrf";

            @Override
            public CsrfToken generateToken(HttpServletRequest request) {
                return new DefaultCsrfToken(HEADER_NAME, PARAMETER_NAME, UUID.randomUUID().toString());
            }

            @Override
            public void saveToken(CsrfToken token, HttpServletRequest request, HttpServletResponse response) {
                ResponseCookie cookie = ResponseCookie.from(COOKIE_NAME, token == null ? "" : token.getToken())
                        .path("/").secure(settings.isSecure()).httpOnly(false).sameSite(settings.sameSite())
                        .maxAge(token == null ? 0 : -1).build();
                response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
            }

            @Override
            public CsrfToken loadToken(HttpServletRequest request) {
                jakarta.servlet.http.Cookie[] cookies = request.getCookies();
                if (cookies == null) return null;
                for (jakarta.servlet.http.Cookie cookie : cookies) {
                    if (COOKIE_NAME.equals(cookie.getName())) {
                        return new DefaultCsrfToken(HEADER_NAME, PARAMETER_NAME, cookie.getValue());
                    }
                }
                return null;
            }
        };
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(@Value("${app.security.cors.allowed-origin}") String origin) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(origin));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-XSRF-TOKEN"));
        config.setExposedHeaders(List.of("X-CSRF-TOKEN"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
