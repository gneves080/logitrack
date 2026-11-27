package com.logitrack.tracking.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.logitrack.tracking.dto.RawEvent;
import com.logitrack.tracking.dto.TrackingEventResponse;
import com.logitrack.tracking.dto.TrackingHistoryResponse;
import com.logitrack.tracking.entity.TrackingEvent;
import com.logitrack.tracking.exception.ForbiddenException;
import com.logitrack.tracking.exception.InvalidEventException;
import com.logitrack.tracking.exception.OrderNotTrackedException;
import com.logitrack.tracking.repository.TrackingEventRepository;
import com.logitrack.tracking.security.AuthenticatedUser;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class TrackingService {

    private final TrackingEventRepository repository;
    private final ObjectMapper objectMapper;

    public TrackingService(TrackingEventRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    /** Converte a mensagem Kafka (JSON) em um registro de histórico e grava no DynamoDB. */
    public void register(String topic, String payload) {
        RawEvent raw;
        try {
            raw = objectMapper.readValue(payload, RawEvent.class);
        } catch (JsonProcessingException e) {
            throw new InvalidEventException("Evento inválido recebido do tópico " + topic, e);
        }
        if (raw.orderId() == null || raw.orderId().isBlank()) {
            throw new InvalidEventException("Evento sem orderId recebido do tópico " + topic);
        }

        Instant occurredAt = raw.occurredAt() != null ? raw.occurredAt() : Instant.now();
        String type = raw.eventType() != null ? raw.eventType() : topic;
        String sortKey = String.format("%013d#%s", occurredAt.toEpochMilli(), type);

        repository.save(new TrackingEvent(raw.orderId(), sortKey, type, describe(type, raw), occurredAt, topic,
                raw.customerId()));
    }

    public TrackingHistoryResponse getHistory(AuthenticatedUser user, String orderId) {
        List<TrackingEvent> events = repository.findByOrderId(orderId);
        if (events.isEmpty()) {
            throw new OrderNotTrackedException("Nenhum evento de rastreamento para o pedido " + orderId);
        }
        if (user.isCliente()) {
            String owner = events.stream().map(TrackingEvent::customerId)
                    .filter(c -> c != null).findFirst().orElse(null);
            if (!user.id().equals(owner)) {
                throw new ForbiddenException("Você não tem permissão para ver o rastreamento deste pedido");
            }
        }
        return new TrackingHistoryResponse(orderId, events.stream().map(TrackingEventResponse::from).toList());
    }

    private String describe(String type, RawEvent raw) {
        return switch (type) {
            case "ORDER_CREATED" -> "Pedido criado";
            case "ORDER_STATUS_CHANGED" -> "Status do pedido alterado para " + raw.status();
            case "DELIVERY_ASSIGNED" -> "Entregador " + raw.driverName() + " atribuído ao pedido";
            default -> "Evento " + type;
        };
    }
}
