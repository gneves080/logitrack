package com.logitrack.user.dto;

import jakarta.validation.constraints.NotBlank;

public record CredentialsRequest(
        @NotBlank(message = "email é obrigatório") String email,
        @NotBlank(message = "password é obrigatório") String password) {
}
