package com.sisolution.backend.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

public final class AuthDtos {
    private AuthDtos() {}
    public record LoginRequest(@NotBlank @Size(max = 254) String identifier, @NotBlank @Size(max = 128) String password) {}
    public record UserResponse(UUID id, String username, String email, String fullName, List<String> roles) {}
    public record TokenResponse(String accessToken, String tokenType, long expiresIn, UserResponse user) {}
    public record ErrorResponse(String code, String message) {}
}
