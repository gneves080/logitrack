package com.logitrack.auth.service;

import com.logitrack.auth.client.UserClient;
import com.logitrack.auth.dto.LoginRequest;
import com.logitrack.auth.dto.TokenResponse;
import com.logitrack.auth.dto.VerifiedUser;
import com.logitrack.auth.exception.InvalidCredentialsException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserClient userClient;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private AuthService authService;

    @Test
    void loginComCredenciaisValidasDevolveToken() {
        LoginRequest request = new LoginRequest("admin@logitrack.com", "admin123");
        VerifiedUser user = new VerifiedUser("1", "admin@logitrack.com", "ADMIN");
        when(userClient.verify(request)).thenReturn(user);
        when(tokenService.generate(user)).thenReturn("jwt-token");
        when(tokenService.getExpirationSeconds()).thenReturn(3600L);

        TokenResponse response = authService.login(request);

        assertEquals("jwt-token", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(3600L, response.expiresIn());
    }

    @Test
    void loginComCredenciaisInvalidasNaoGeraToken() {
        LoginRequest request = new LoginRequest("x@x.com", "errada");
        when(userClient.verify(request)).thenThrow(new InvalidCredentialsException("Credenciais inválidas"));

        assertThrows(InvalidCredentialsException.class, () -> authService.login(request));
        verify(tokenService, never()).generate(any());
    }
}
