package com.logitrack.tracking.dto;

import java.util.List;

public record TrackingHistoryResponse(String orderId, List<TrackingEventResponse> events) {
}
