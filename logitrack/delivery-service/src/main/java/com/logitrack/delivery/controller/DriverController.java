package com.logitrack.delivery.controller;

import com.logitrack.delivery.dto.DriverRequest;
import com.logitrack.delivery.dto.DriverResponse;
import com.logitrack.delivery.service.DriverService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/drivers")
@Tag(name = "Entregadores")
public class DriverController {

    private final DriverService service;

    public DriverController(DriverService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista os entregadores (ADMIN, ENTREGADOR)")
    public List<DriverResponse> list() {
        return service.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastra um entregador (ADMIN)")
    public DriverResponse create(@Valid @RequestBody DriverRequest request) {
        return service.create(request.name());
    }
}
