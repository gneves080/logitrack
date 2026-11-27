package com.logitrack.tracking.security;

import org.springframework.security.oauth2.jwt.Jwt;

/** Dados do usuário autenticado, extraídos das claims do token JWT. */
public record AuthenticatedUser(String id, String role) {

    public static AuthenticatedUser from(Jwt jwt) {
        return new AuthenticatedUser(jwt.getClaimAsString("userId"), jwt.getClaimAsString("role"));
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public boolean isCliente() {
        return "CLIENTE".equals(role);
    }
}
