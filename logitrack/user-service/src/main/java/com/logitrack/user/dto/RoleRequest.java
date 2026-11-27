package com.logitrack.user.dto;

import com.logitrack.user.entity.Role;
import jakarta.validation.constraints.NotNull;

public record RoleRequest(@NotNull(message = "role é obrigatória") Role role) {
}
