package com.logitrack.user.service;

import com.logitrack.user.dto.CreateUserRequest;
import com.logitrack.user.dto.RegisterRequest;
import com.logitrack.user.dto.UserResponse;
import com.logitrack.user.dto.VerifiedUserResponse;
import com.logitrack.user.entity.Role;
import com.logitrack.user.entity.User;
import com.logitrack.user.exception.EmailAlreadyUsedException;
import com.logitrack.user.exception.ForbiddenException;
import com.logitrack.user.exception.InvalidCredentialsException;
import com.logitrack.user.exception.UserNotFoundException;
import com.logitrack.user.repository.UserRepository;
import com.logitrack.user.security.AuthenticatedUser;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Auto-cadastro público: sempre cria um CLIENTE (ninguém se promove sozinho). */
    @Transactional
    public UserResponse register(RegisterRequest request) {
        return UserResponse.from(persist(request.name(), request.email(), request.password(), Role.CLIENTE));
    }

    /** Criação feita por um ADMIN, com a role escolhida. */
    @Transactional
    public UserResponse create(CreateUserRequest request) {
        return UserResponse.from(persist(request.name(), request.email(), request.password(), request.role()));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> list() {
        return repository.findAll().stream().map(UserResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id, AuthenticatedUser requester) {
        if (!requester.isAdmin() && !String.valueOf(id).equals(requester.id())) {
            throw new ForbiddenException("Você não tem permissão para ver o usuário " + id);
        }
        return UserResponse.from(getOrThrow(id));
    }

    @Transactional
    public UserResponse changeRole(Long id, Role role) {
        User user = getOrThrow(id);
        user.changeRole(role);
        return UserResponse.from(repository.save(user));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    /** Usado pelo auth-service (endpoint interno) para validar e-mail e senha. */
    @Transactional(readOnly = true)
    public VerifiedUserResponse verifyCredentials(String email, String password) {
        User user = repository.findByEmail(normalize(email))
                .orElseThrow(() -> new InvalidCredentialsException("Credenciais inválidas"));
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new InvalidCredentialsException("Credenciais inválidas");
        }
        return new VerifiedUserResponse(String.valueOf(user.getId()), user.getEmail(), user.getRole().name());
    }

    private User persist(String name, String email, String password, Role role) {
        String normalized = normalize(email);
        if (repository.existsByEmail(normalized)) {
            throw new EmailAlreadyUsedException("E-mail já cadastrado: " + normalized);
        }
        return repository.save(new User(name.trim(), normalized, passwordEncoder.encode(password), role));
    }

    private User getOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new UserNotFoundException("Usuário não encontrado: " + id));
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
