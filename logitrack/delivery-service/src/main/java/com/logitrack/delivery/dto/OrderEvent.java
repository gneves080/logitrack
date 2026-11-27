package com.logitrack.delivery.dto;

import java.time.Instant;

/** Evento consumido do tópico order-created (contrato publicado pelo order-service). */
public record OrderEvent(
        String orderId,
        String customerId,
        String eventType,
        String status,
        String origin,
        String destination,
        Instant occurredAt) {
}
