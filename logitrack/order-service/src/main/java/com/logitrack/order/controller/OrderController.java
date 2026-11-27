package com.logitrack.order.controller;

import com.logitrack.order.dto.CreateOrderRequest;
import com.logitrack.order.dto.OrderResponse;
import com.logitrack.order.dto.UpdateStatusRequest;
import com.logitrack.order.security.AuthenticatedUser;
import com.logitrack.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/orders")
@Tag(name = "Pedidos")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria um pedido e publica o evento order-created (CLIENTE, ADMIN)")
    public OrderResponse create(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                @Valid @RequestBody CreateOrderRequest request) {
        return service.create(AuthenticatedUser.from(jwt), request);
    }

    @GetMapping
    @Operation(summary = "Lista pedidos (CLIENTE vê só os seus; ADMIN e ENTREGADOR veem todos)")
    public List<OrderResponse> list(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return service.list(AuthenticatedUser.from(jwt));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta um pedido")
    public OrderResponse findById(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        return service.findById(AuthenticatedUser.from(jwt), id);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Avança o status do pedido (ADMIN, ENTREGADOR). Transições inválidas retornam 422")
    public OrderResponse updateStatus(@PathVariable String id, @Valid @RequestBody UpdateStatusRequest request) {
        return service.updateStatus(id, request.status());
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancela o pedido enquanto estiver CRIADO (dono do pedido ou ADMIN)")
    public OrderResponse cancel(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        return service.cancel(AuthenticatedUser.from(jwt), id);
    }
}
