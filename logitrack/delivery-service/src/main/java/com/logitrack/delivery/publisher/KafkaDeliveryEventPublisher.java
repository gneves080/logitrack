package com.logitrack.delivery.publisher;

import com.logitrack.delivery.config.KafkaConfig;
import com.logitrack.delivery.dto.DeliveryEvent;
import com.logitrack.delivery.exception.EventPublishException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class KafkaDeliveryEventPublisher implements DeliveryEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaDeliveryEventPublisher.class);

    private final KafkaTemplate<String, DeliveryEvent> kafkaTemplate;

    public KafkaDeliveryEventPublisher(KafkaTemplate<String, DeliveryEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publishAssigned(DeliveryEvent event) {
        try {
            kafkaTemplate.send(KafkaConfig.DELIVERY_ASSIGNED_TOPIC, event.orderId(), event).get(5, TimeUnit.SECONDS);
            log.info("Evento DELIVERY_ASSIGNED publicado (pedido {})", event.orderId());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new EventPublishException("Publicação interrompida para o pedido " + event.orderId(), e);
        } catch (Exception e) {
            throw new EventPublishException("Falha ao publicar evento de entrega do pedido " + event.orderId(), e);
        }
    }
}
