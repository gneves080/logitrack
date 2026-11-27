package com.logitrack.auth.service;

import com.logitrack.auth.client.UserClient;
import com.logitrack.auth.dto.LoginRequest;
import com.logitrack.auth.dto.TokenResponse;
import com.logitrack.auth.dto.VerifiedUser;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserClient userClient;
    private final TokenService tokenService;

    public AuthService(UserClient userClient, TokenService tokenService) {
        this.userClient = userClient;
        this.tokenService = tokenService;
    }

    public TokenResponse login(LoginRequest request) {
        VerifiedUser user = userClient.verify(request);
        String token = tokenService.generate(user);
        return new TokenResponse(token, "Bearer", tokenService.getExpirationSeconds());
    }
}
