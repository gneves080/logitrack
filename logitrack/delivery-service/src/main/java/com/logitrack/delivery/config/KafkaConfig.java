package com.logitrack.delivery.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConfig {

    public static final String ORDER_CREATED_TOPIC = "order-created";
    public static final String DELIVERY_ASSIGNED_TOPIC = "delivery-assigned";

    @Bean
    public NewTopic deliveryAssignedTopic() {
        return TopicBuilder.name(DELIVERY_ASSIGNED_TOPIC).partitions(1).replicas(1).build();
    }

    /** Até 3 novas tentativas (1s de intervalo) antes de descartar a mensagem com erro. */
    @Bean
    public DefaultErrorHandler kafkaErrorHandler() {
        return new DefaultErrorHandler(new FixedBackOff(1000L, 3L));
    }
}
