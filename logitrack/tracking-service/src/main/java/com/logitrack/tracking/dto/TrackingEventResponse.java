package com.logitrack.tracking.dto;

import com.logitrack.tracking.entity.TrackingEvent;

import java.time.Instant;

public record TrackingEventResponse(String eventType, String description, Instant occurredAt, String source) {
    public static TrackingEventResponse from(TrackingEvent e) {
        return new TrackingEventResponse(e.eventType(), e.description(), e.occurredAt(), e.source());
    }
}
