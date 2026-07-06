package com.sebag.itsm.application.auth;

import java.util.Set;

public record AuthenticatedUser(
        Long id,
        String username,
        String fullName,
        Set<String> roles
) {

    public boolean hasRole(String roleName) {
        return roles.contains(roleName);
    }
}
