package com.logitrack.user.config;

import com.logitrack.user.dto.CreateUserRequest;
import com.logitrack.user.entity.Role;
import com.logitrack.user.repository.UserRepository;
import com.logitrack.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Cria usuários de demonstração (um por role) na primeira inicialização. Apenas para ambiente de estudo. */
@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository repository;
    private final UserService service;

    public DataSeeder(UserRepository repository, UserService service) {
        this.repository = repository;
        this.service = service;
    }

    @Override
    public void run(ApplicationArguments args) {
        seed("Administrador", "admin@logitrack.com", "admin123", Role.ADMIN);
        seed("Cliente Demo", "cliente@logitrack.com", "cliente123", Role.CLIENTE);
        seed("Entregador Demo", "entregador@logitrack.com", "entregador123", Role.ENTREGADOR);
    }

    private void seed(String name, String email, String password, Role role) {
        if (!repository.existsByEmail(email)) {
            service.create(new CreateUserRequest(name, email, password, role));
            log.info("Usuário de demonstração criado: {} ({})", email, role);
        }
    }
}
