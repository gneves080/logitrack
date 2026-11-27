package com.logitrack.delivery.dto;

import java.time.Instant;

/** Evento publicado no tópico delivery-assigned. */
public record DeliveryEvent(
        String orderId,
        String driverId,
        String driverName,
        String eventType,
        Instant occurredAt) {
}
