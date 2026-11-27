package com.logitrack.order.publisher;

import com.logitrack.order.config.KafkaTopicConfig;
import com.logitrack.order.dto.OrderEvent;
import com.logitrack.order.exception.EventPublishException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class KafkaOrderEventPublisher implements OrderEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaOrderEventPublisher.class);

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public KafkaOrderEventPublisher(KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publishCreated(OrderEvent event) {
        send(KafkaTopicConfig.ORDER_CREATED_TOPIC, event);
    }

    @Override
    public void publishStatusChanged(OrderEvent event) {
        send(KafkaTopicConfig.ORDER_STATUS_CHANGED_TOPIC, event);
    }

    private void send(String topic, OrderEvent event) {
        try {
            // Envio síncrono: se o Kafka estiver fora, a transação do pedido é desfeita e a API responde 503.
            kafkaTemplate.send(topic, event.orderId(), event).get(5, TimeUnit.SECONDS);
            log.info("Evento {} publicado no tópico {} (pedido {})", event.eventType(), topic, event.orderId());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new EventPublishException("Publicação interrompida para o pedido " + event.orderId(), e);
        } catch (Exception e) {
            throw new EventPublishException("Falha ao publicar evento do pedido " + event.orderId() + " no Kafka", e);
        }
    }
}
