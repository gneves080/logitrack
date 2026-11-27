package com.logitrack.delivery.service;

import com.logitrack.delivery.dto.DriverResponse;
import com.logitrack.delivery.entity.Driver;
import com.logitrack.delivery.repository.DriverRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DriverService {

    private final DriverRepository repository;

    public DriverService(DriverRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public DriverResponse create(String name) {
        return DriverResponse.from(repository.save(new Driver(name.trim())));
    }

    @Transactional(readOnly = true)
    public List<DriverResponse> list() {
        return repository.findAll().stream().map(DriverResponse::from).toList();
    }
}
