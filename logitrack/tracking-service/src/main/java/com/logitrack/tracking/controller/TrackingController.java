package com.logitrack.tracking.controller;

import com.logitrack.tracking.dto.TrackingHistoryResponse;
import com.logitrack.tracking.security.AuthenticatedUser;
import com.logitrack.tracking.service.TrackingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tracking")
@Tag(name = "Rastreamento")
public class TrackingController {

    private final TrackingService service;

    public TrackingController(TrackingService service) {
        this.service = service;
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Histórico de eventos do pedido (CLIENTE só vê os seus pedidos)")
    public TrackingHistoryResponse history(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                           @PathVariable String orderId) {
        return service.getHistory(AuthenticatedUser.from(jwt), orderId);
    }
}
