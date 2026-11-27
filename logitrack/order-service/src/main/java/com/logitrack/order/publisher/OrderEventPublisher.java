package com.logitrack.order.publisher;

import com.logitrack.order.dto.OrderEvent;

/** Abstração da mensageria: o OrderService não conhece o Kafka (inversão de dependência). */
public interface OrderEventPublisher {
    void publishCreated(OrderEvent event);

    void publishStatusChanged(OrderEvent event);
}
