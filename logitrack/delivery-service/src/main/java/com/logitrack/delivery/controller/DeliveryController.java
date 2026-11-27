package com.logitrack.delivery.controller;

import com.logitrack.delivery.dto.DeliveryResponse;
import com.logitrack.delivery.service.DeliveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/deliveries")
@Tag(name = "Entregas")
public class DeliveryController {

    private final DeliveryService service;

    public DeliveryController(DeliveryService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista as entregas (ADMIN, ENTREGADOR)")
    public List<DeliveryResponse> list() {
        return service.list();
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "Consulta a entrega de um pedido (ADMIN, ENTREGADOR)")
    public DeliveryResponse findByOrderId(@PathVariable String orderId) {
        return service.findByOrderId(orderId);
    }
}
