package com.sebag.itsm.application.auth;

import java.util.Set;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds,
        String username,
        String fullName,
        Set<String> roles
) {
}
