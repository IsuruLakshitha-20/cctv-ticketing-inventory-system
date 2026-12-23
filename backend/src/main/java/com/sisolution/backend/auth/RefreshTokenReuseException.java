package com.sisolution.backend.auth;

import org.springframework.http.HttpStatus;

public final class RefreshTokenReuseException extends AuthException {
    public RefreshTokenReuseException() {
        super(HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN", "Refresh token is invalid or expired.");
    }
}
