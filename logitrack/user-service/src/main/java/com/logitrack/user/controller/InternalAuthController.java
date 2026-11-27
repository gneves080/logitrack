package com.logitrack.user.controller;

import com.logitrack.user.dto.CredentialsRequest;
import com.logitrack.user.dto.VerifiedUserResponse;
import com.logitrack.user.exception.InvalidInternalKeyException;
import com.logitrack.user.service.UserService;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Endpoint interno, chamado apenas pelo auth-service e protegido por uma chave compartilhada. */
@RestController
@RequestMapping("/internal/auth")
@Hidden
public class InternalAuthController {

    private final UserService service;
    private final String internalKey;

    public InternalAuthController(UserService service, @Value("${internal.api-key}") String internalKey) {
        this.service = service;
        this.internalKey = internalKey;
    }

    @PostMapping("/verify")
    public VerifiedUserResponse verify(@RequestHeader(value = "X-Internal-Key", required = false) String key,
                                       @Valid @RequestBody CredentialsRequest request) {
        if (key == null || !MessageDigest.isEqual(key.getBytes(StandardCharsets.UTF_8),
                internalKey.getBytes(StandardCharsets.UTF_8))) {
            throw new InvalidInternalKeyException("Chave interna inválida");
        }
        return service.verifyCredentials(request.email(), request.password());
    }
}
