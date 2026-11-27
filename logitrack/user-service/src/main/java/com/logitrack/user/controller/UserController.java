package com.logitrack.user.controller;

import com.logitrack.user.dto.CreateUserRequest;
import com.logitrack.user.dto.RegisterRequest;
import com.logitrack.user.dto.RoleRequest;
import com.logitrack.user.dto.UserResponse;
import com.logitrack.user.security.AuthenticatedUser;
import com.logitrack.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users")
@Tag(name = "Usuários")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Auto-cadastro público (cria um CLIENTE)")
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return service.register(request);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria um usuário com a role escolhida (ADMIN)")
    public UserResponse create(@Valid @RequestBody CreateUserRequest request) {
        return service.create(request);
    }

    @GetMapping
    @Operation(summary = "Lista todos os usuários (ADMIN)")
    public List<UserResponse> list() {
        return service.list();
    }

    @GetMapping("/me")
    @Operation(summary = "Dados do usuário autenticado")
    public UserResponse me(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        AuthenticatedUser user = AuthenticatedUser.from(jwt);
        return service.findById(Long.valueOf(user.id()), user);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca usuário por id (ADMIN ou o próprio usuário)")
    public UserResponse findById(@PathVariable Long id, @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return service.findById(id, AuthenticatedUser.from(jwt));
    }

    @PutMapping("/{id}/role")
    @Operation(summary = "Altera a role de um usuário (ADMIN)")
    public UserResponse changeRole(@PathVariable Long id, @Valid @RequestBody RoleRequest request) {
        return service.changeRole(id, request.role());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove um usuário (ADMIN)")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
