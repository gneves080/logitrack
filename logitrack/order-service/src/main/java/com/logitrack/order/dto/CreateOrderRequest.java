package com.logitrack.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateOrderRequest(
        @NotBlank(message = "origin é obrigatório") @Size(max = 200) String origin,
        @NotBlank(message = "destination é obrigatório") @Size(max = 200) String destination,
        @Size(max = 500) String description) {
}
