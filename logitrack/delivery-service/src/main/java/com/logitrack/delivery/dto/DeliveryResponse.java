package com.logitrack.delivery.dto;

import com.logitrack.delivery.entity.Delivery;
import com.logitrack.delivery.entity.DeliveryStatus;

import java.time.Instant;

public record DeliveryResponse(Long id, String orderId, Long driverId, DeliveryStatus status, Instant assignedAt) {
    public static DeliveryResponse from(Delivery d) {
        return new DeliveryResponse(d.getId(), d.getOrderId(), d.getDriverId(), d.getStatus(), d.getAssignedAt());
    }
}
