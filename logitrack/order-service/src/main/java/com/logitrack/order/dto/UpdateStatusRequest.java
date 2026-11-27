package com.logitrack.order.dto;

import com.logitrack.order.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(@NotNull(message = "status é obrigatório") OrderStatus status) {
}
