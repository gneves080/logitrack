package com.logitrack.tracking.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;

/** União dos campos dos eventos order-created, order-status-changed e delivery-assigned. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RawEvent(
        String orderId,
        String customerId,
        String eventType,
        String status,
        String driverId,
        String driverName,
        Instant occurredAt) {
}
