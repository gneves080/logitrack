package com.logitrack.tracking.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.logitrack.tracking.dto.TrackingHistoryResponse;
import com.logitrack.tracking.entity.TrackingEvent;
import com.logitrack.tracking.exception.ForbiddenException;
import com.logitrack.tracking.exception.InvalidEventException;
import com.logitrack.tracking.exception.OrderNotTrackedException;
import com.logitrack.tracking.repository.TrackingEventRepository;
import com.logitrack.tracking.security.AuthenticatedUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrackingServiceTest {

    @Mock
    private TrackingEventRepository repository;

    private TrackingService service;

    @BeforeEach
    void setUp() {
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        service = new TrackingService(repository, mapper);
    }

    @Test
    void registraEventoDeCriacaoDePedido() {
        String json = "{\"orderId\":\"o1\",\"customerId\":\"c1\",\"eventType\":\"ORDER_CREATED\","
                + "\"status\":\"CRIADO\",\"occurredAt\":\"2026-11-27T10:00:00Z\"}";

        service.register("order-created", json);

        ArgumentCaptor<TrackingEvent> captor = ArgumentCaptor.forClass(TrackingEvent.class);
        verify(repository).save(captor.capture());
        TrackingEvent saved = captor.getValue();
        assertEquals("o1", saved.orderId());
        assertEquals("c1", saved.customerId());
        assertEquals("Pedido criado", saved.description());
        assertEquals("order-created", saved.source());
    }

    @Test
    void registraAtribuicaoDeEntregador() {
        String json = "{\"orderId\":\"o1\",\"driverId\":\"2\",\"driverName\":\"Marina\","
                + "\"eventType\":\"DELIVERY_ASSIGNED\",\"occurredAt\":\"2026-11-27T10:00:05Z\"}";

        service.register("delivery-assigned", json);

        ArgumentCaptor<TrackingEvent> captor = ArgumentCaptor.forClass(TrackingEvent.class);
        verify(repository).save(captor.capture());
        assertEquals("Entregador Marina atribuído ao pedido", captor.getValue().description());
    }

    @Test
    void eventoSemOrderIdEhRejeitado() {
        assertThrows(InvalidEventException.class, () -> service.register("order-created", "{\"eventType\":\"X\"}"));
        verify(repository, never()).save(any());
    }

    @Test
    void jsonMalformadoEhRejeitado() {
        assertThrows(InvalidEventException.class, () -> service.register("order-created", "nao-e-json"));
    }

    @Test
    void historicoDePedidoSemEventosLancaExcecao() {
        when(repository.findByOrderId("o9")).thenReturn(List.of());

        assertThrows(OrderNotTrackedException.class,
                () -> service.getHistory(new AuthenticatedUser("a1", "ADMIN"), "o9"));
    }

    @Test
    void donoDoPedidoVeOHistorico() {
        when(repository.findByOrderId("o1")).thenReturn(List.of(
                new TrackingEvent("o1", "k1", "ORDER_CREATED", "Pedido criado", Instant.now(), "order-created", "c1")));

        TrackingHistoryResponse response = service.getHistory(new AuthenticatedUser("c1", "CLIENTE"), "o1");

        assertEquals(1, response.events().size());
    }

    @Test
    void clienteNaoVeHistoricoDePedidoDeOutroCliente() {
        when(repository.findByOrderId("o1")).thenReturn(List.of(
                new TrackingEvent("o1", "k1", "ORDER_CREATED", "Pedido criado", Instant.now(), "order-created", "c1")));

        assertThrows(ForbiddenException.class,
                () -> service.getHistory(new AuthenticatedUser("c2", "CLIENTE"), "o1"));
    }
}
