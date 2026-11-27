package com.logitrack.order.dto;

import java.time.Instant;

/**
 * Contrato dos eventos publicados pelo order-service.
 * eventType: ORDER_CREATED (tópico order-created) ou ORDER_STATUS_CHANGED (tópico order-status-changed).
 */
public record OrderEvent(
        String orderId,
        String customerId,
        String eventType,
        String status,
        String origin,
        String destination,
        Instant occurredAt) {
}
