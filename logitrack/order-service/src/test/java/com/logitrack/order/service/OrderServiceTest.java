package com.logitrack.order.service;

import com.logitrack.order.dto.CreateOrderRequest;
import com.logitrack.order.dto.OrderEvent;
import com.logitrack.order.dto.OrderResponse;
import com.logitrack.order.entity.Order;
import com.logitrack.order.entity.OrderStatus;
import com.logitrack.order.exception.ForbiddenException;
import com.logitrack.order.exception.InvalidStatusTransitionException;
import com.logitrack.order.exception.OrderNotFoundException;
import com.logitrack.order.publisher.OrderEventPublisher;
import com.logitrack.order.repository.OrderRepository;
import com.logitrack.order.security.AuthenticatedUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final AuthenticatedUser CLIENTE_1 = new AuthenticatedUser("c1", "CLIENTE");
    private static final AuthenticatedUser CLIENTE_2 = new AuthenticatedUser("c2", "CLIENTE");
    private static final AuthenticatedUser ADMIN = new AuthenticatedUser("a1", "ADMIN");

    @Mock
    private OrderRepository repository;

    @Mock
    private OrderEventPublisher publisher;

    @InjectMocks
    private OrderService service;

    private Order orderOf(String customerId) {
        return new Order(customerId, "Rua A", "Rua B", "Caixa");
    }

    @Test
    void criarPedidoSalvaComStatusCriadoEPublicaEventoOrderCreated() {
        when(repository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse response = service.create(CLIENTE_1, new CreateOrderRequest("Rua A", "Rua B", "Caixa"));

        assertEquals(OrderStatus.CRIADO, response.status());
        ArgumentCaptor<OrderEvent> captor = ArgumentCaptor.forClass(OrderEvent.class);
        verify(publisher).publishCreated(captor.capture());
        assertEquals("ORDER_CREATED", captor.getValue().eventType());
        assertEquals("c1", captor.getValue().customerId());
    }

    @Test
    void atualizarStatusSegueASequenciaEPublicaEvento() {
        Order order = orderOf("c1");
        when(repository.findById("o1")).thenReturn(Optional.of(order));

        OrderResponse response = service.updateStatus("o1", OrderStatus.COLETADO);

        assertEquals(OrderStatus.COLETADO, response.status());
        verify(publisher).publishStatusChanged(any(OrderEvent.class));
    }

    @Test
    void transicaoInvalidaEhRejeitadaSemPublicarEvento() {
        Order order = orderOf("c1");
        when(repository.findById("o1")).thenReturn(Optional.of(order));

        assertThrows(InvalidStatusTransitionException.class, () -> service.updateStatus("o1", OrderStatus.ENTREGUE));
        verify(publisher, never()).publishStatusChanged(any());
    }

    @Test
    void cancelarPeloEndpointDeStatusNaoEhPermitido() {
        assertThrows(InvalidStatusTransitionException.class, () -> service.updateStatus("o1", OrderStatus.CANCELADO));
    }

    @Test
    void donoPodeCancelarPedidoCriado() {
        Order order = orderOf("c1");
        when(repository.findById("o1")).thenReturn(Optional.of(order));

        OrderResponse response = service.cancel(CLIENTE_1, "o1");

        assertEquals(OrderStatus.CANCELADO, response.status());
    }

    @Test
    void naoEhPossivelCancelarPedidoJaColetado() {
        Order order = orderOf("c1");
        order.changeStatus(OrderStatus.COLETADO);
        when(repository.findById("o1")).thenReturn(Optional.of(order));

        assertThrows(InvalidStatusTransitionException.class, () -> service.cancel(CLIENTE_1, "o1"));
    }

    @Test
    void clienteNaoPodeCancelarPedidoDeOutroCliente() {
        Order order = orderOf("c1");
        when(repository.findById("o1")).thenReturn(Optional.of(order));

        assertThrows(ForbiddenException.class, () -> service.cancel(CLIENTE_2, "o1"));
    }

    @Test
    void adminPodeCancelarPedidoDeQualquerCliente() {
        Order order = orderOf("c1");
        when(repository.findById("o1")).thenReturn(Optional.of(order));

        assertEquals(OrderStatus.CANCELADO, service.cancel(ADMIN, "o1").status());
    }

    @Test
    void clienteNaoPodeConsultarPedidoDeOutroCliente() {
        when(repository.findById("o1")).thenReturn(Optional.of(orderOf("c1")));

        assertThrows(ForbiddenException.class, () -> service.findById(CLIENTE_2, "o1"));
    }

    @Test
    void consultarPedidoInexistenteLancaExcecao() {
        when(repository.findById("x")).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> service.findById(ADMIN, "x"));
    }
}
