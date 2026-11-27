package com.logitrack.delivery.consumer;

import com.logitrack.delivery.dto.OrderEvent;
import com.logitrack.delivery.service.DeliveryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderCreatedConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderCreatedConsumer.class);

    private final DeliveryService deliveryService;

    public OrderCreatedConsumer(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @KafkaListener(topics = "order-created", groupId = "delivery-group")
    public void consume(OrderEvent event) {
        log.info("Evento order-created recebido: pedido {}", event.orderId());
        deliveryService.assignDriver(event);
    }
}
