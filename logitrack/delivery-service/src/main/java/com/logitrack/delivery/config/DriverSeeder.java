package com.logitrack.delivery.config;

import com.logitrack.delivery.entity.Driver;
import com.logitrack.delivery.repository.DriverRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/** Cadastra entregadores de demonstração quando a tabela está vazia. */
@Component
public class DriverSeeder implements ApplicationRunner {

    private final DriverRepository repository;

    public DriverSeeder(DriverRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repository.count() == 0) {
            repository.saveAll(List.of(new Driver("Carlos Silva"), new Driver("Marina Souza"), new Driver("Paulo Lima")));
        }
    }
}
