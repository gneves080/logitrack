package com.logitrack.tracking.consumer;

import com.logitrack.tracking.service.TrackingService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Escuta os três tópicos do sistema e grava cada evento no histórico do pedido. */
@Component
public class TrackingConsumer {

    private static final Logger log = LoggerFactory.getLogger(TrackingConsumer.class);

    private final TrackingService service;

    public TrackingConsumer(TrackingService service) {
        this.service = service;
    }

    @KafkaListener(topics = {"order-created", "order-status-changed", "delivery-assigned"}, groupId = "tracking-group")
    public void consume(ConsumerRecord<String, String> record) {
        log.info("Evento recebido do tópico {} (chave {})", record.topic(), record.key());
        service.register(record.topic(), record.value());
    }
}
