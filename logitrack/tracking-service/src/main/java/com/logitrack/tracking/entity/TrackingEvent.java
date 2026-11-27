package com.logitrack.tracking.entity;

import java.time.Instant;

/**
 * Item da tabela DynamoDB "tracking_events".
 * Chave de partição: orderId. Chave de ordenação: sortKey (epoch em ms + tipo), que mantém o histórico em ordem cronológica.
 */
public record TrackingEvent(
        String orderId,
        String sortKey,
        String eventType,
        String description,
        Instant occurredAt,
        String source,
        String customerId) {
}
