package com.logitrack.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "name é obrigatório") @Size(max = 120) String name,
        @NotBlank(message = "email é obrigatório") @Email(message = "email inválido") String email,
        @NotBlank(message = "password é obrigatório") @Size(min = 6, max = 72, message = "password deve ter de 6 a 72 caracteres") String password) {
}
