package com.sebag.itsm.application.auth;

import java.util.Set;

public record CurrentUserResponse(
        Long id,
        String username,
        String fullName,
        Set<String> roles
) {
}
