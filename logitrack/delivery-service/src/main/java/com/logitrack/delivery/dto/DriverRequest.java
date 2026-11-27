package com.logitrack.delivery.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DriverRequest(@NotBlank(message = "name é obrigatório") @Size(max = 120) String name) {
}
