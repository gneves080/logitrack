package com.logitrack.user.service;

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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService service;

    @Test
    void registerCriaClienteComSenhaCriptografada() {
        when(repository.existsByEmail("ana@email.com")).thenReturn(false);
        when(passwordEncoder.encode("segredo1")).thenReturn("hash");
        when(repository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse response = service.register(new RegisterRequest("Ana", "Ana@Email.com", "segredo1"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(repository).save(captor.capture());
        assertEquals("hash", captor.getValue().getPasswordHash());
        assertEquals(Role.CLIENTE, captor.getValue().getRole());
        assertEquals("ana@email.com", response.email());
    }

    @Test
    void registerComEmailDuplicadoLancaExcecao() {
        when(repository.existsByEmail("ana@email.com")).thenReturn(true);

        assertThrows(EmailAlreadyUsedException.class,
                () -> service.register(new RegisterRequest("Ana", "ana@email.com", "segredo1")));
        verify(repository, never()).save(any());
    }

    @Test
    void verifyCredentialsComSenhaCorretaDevolveUsuario() {
        User user = new User("Ana", "ana@email.com", "hash", Role.ENTREGADOR);
        when(repository.findByEmail("ana@email.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("segredo1", "hash")).thenReturn(true);

        VerifiedUserResponse response = service.verifyCredentials("ana@email.com", "segredo1");

        assertEquals("ENTREGADOR", response.role());
    }

    @Test
    void verifyCredentialsComSenhaErradaLancaExcecao() {
        User user = new User("Ana", "ana@email.com", "hash", Role.CLIENTE);
        when(repository.findByEmail("ana@email.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("errada", "hash")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> service.verifyCredentials("ana@email.com", "errada"));
    }

    @Test
    void clienteNaoPodeVerOutroUsuario() {
        AuthenticatedUser cliente = new AuthenticatedUser("5", "CLIENTE");

        assertThrows(ForbiddenException.class, () -> service.findById(7L, cliente));
    }

    @Test
    void alterarRoleDeUsuarioInexistenteLancaExcecao() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> service.changeRole(99L, Role.ADMIN));
    }
}
