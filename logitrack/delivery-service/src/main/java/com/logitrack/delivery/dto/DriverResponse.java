package com.logitrack.delivery.dto;

import com.logitrack.delivery.entity.Driver;

public record DriverResponse(Long id, String name, boolean active) {
    public static DriverResponse from(Driver d) {
        return new DriverResponse(d.getId(), d.getName(), d.isActive());
    }
}
