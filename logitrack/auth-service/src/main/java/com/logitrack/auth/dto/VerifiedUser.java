package com.logitrack.auth.dto;

/** Resposta do user-service após validar as credenciais. */
public record VerifiedUser(String id, String email, String role) {
}
