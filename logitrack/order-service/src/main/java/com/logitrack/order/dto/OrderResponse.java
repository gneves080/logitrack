package com.logitrack.order.dto;

import com.logitrack.order.entity.Order;
import com.logitrack.order.entity.OrderStatus;

import java.time.Instant;

public record OrderResponse(String id, String customerId, String origin, String destination, String description,
                            OrderStatus status, Instant createdAt, Instant updatedAt) {

    public static OrderResponse from(Order o) {
        return new OrderResponse(o.getId(), o.getCustomerId(), o.getOrigin(), o.getDestination(),
                o.getDescription(), o.getStatus(), o.getCreatedAt(), o.getUpdatedAt());
    }
}
