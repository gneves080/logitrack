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
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class OrderService {

    static final String ORDER_CREATED = "ORDER_CREATED";
    static final String ORDER_STATUS_CHANGED = "ORDER_STATUS_CHANGED";

    private final OrderRepository repository;
    private final OrderEventPublisher publisher;

    public OrderService(OrderRepository repository, OrderEventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    @Transactional
    public OrderResponse create(AuthenticatedUser user, CreateOrderRequest request) {
        Order order = repository.save(new Order(user.id(), request.origin().trim(),
                request.destination().trim(), request.description()));
        publisher.publishCreated(toEvent(order, ORDER_CREATED));
        return OrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> list(AuthenticatedUser user) {
        List<Order> orders = user.isCliente()
                ? repository.findByCustomerIdOrderByCreatedAtDesc(user.id())
                : repository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        return orders.stream().map(OrderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(AuthenticatedUser user, String id) {
        Order order = getOrThrow(id);
        if (user.isCliente() && !order.getCustomerId().equals(user.id())) {
            throw new ForbiddenException("Você não tem permissão para ver este pedido");
        }
        return OrderResponse.from(order);
    }

    /** Avança o pedido na sequência CRIADO -> COLETADO -> EM_ROTA -> ENTREGUE. Cancelamento tem endpoint próprio. */
    @Transactional
    public OrderResponse updateStatus(String id, OrderStatus next) {
        if (next == OrderStatus.CANCELADO) {
            throw new InvalidStatusTransitionException("Para cancelar um pedido use POST /orders/{id}/cancel");
        }
        return transition(getOrThrow(id), next);
    }

    @Transactional
    public OrderResponse cancel(AuthenticatedUser user, String id) {
        Order order = getOrThrow(id);
        if (!user.isAdmin() && !order.getCustomerId().equals(user.id())) {
            throw new ForbiddenException("Você só pode cancelar os seus próprios pedidos");
        }
        return transition(order, OrderStatus.CANCELADO);
    }

    private OrderResponse transition(Order order, OrderStatus next) {
        OrderStatus current = order.getStatus();
        if (!current.canTransitionTo(next)) {
            throw new InvalidStatusTransitionException("Transição de status inválida: " + current + " -> " + next);
        }
        order.changeStatus(next);
        repository.save(order);
        publisher.publishStatusChanged(toEvent(order, ORDER_STATUS_CHANGED));
        return OrderResponse.from(order);
    }

    private Order getOrThrow(String id) {
        return repository.findById(id).orElseThrow(() -> new OrderNotFoundException("Pedido não encontrado: " + id));
    }

    private OrderEvent toEvent(Order order, String eventType) {
        return new OrderEvent(order.getId(), order.getCustomerId(), eventType, order.getStatus().name(),
                order.getOrigin(), order.getDestination(), Instant.now());
    }
}
