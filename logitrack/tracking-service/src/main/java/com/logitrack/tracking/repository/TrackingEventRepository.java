package com.logitrack.tracking.repository;

import com.logitrack.tracking.entity.TrackingEvent;

import java.util.List;

public interface TrackingEventRepository {
    void save(TrackingEvent event);

    /** Eventos do pedido em ordem cronológica. */
    List<TrackingEvent> findByOrderId(String orderId);
}
