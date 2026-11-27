package com.logitrack.auth.client;

import com.logitrack.auth.dto.LoginRequest;
import com.logitrack.auth.dto.VerifiedUser;
import com.logitrack.auth.exception.InvalidCredentialsException;
import com.logitrack.auth.exception.UserServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Cliente HTTP do user-service (dono dos usuários e das senhas). */
@Component
public class UserClient {

    private final RestClient restClient;
    private final String internalKey;

    public UserClient(RestClient.Builder builder,
                      @Value("${user-service.url}") String baseUrl,
                      @Value("${internal.api-key}") String internalKey) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);
        this.restClient = builder.baseUrl(baseUrl).requestFactory(factory).build();
        this.internalKey = internalKey;
    }

    public VerifiedUser verify(LoginRequest credentials) {
        try {
            return restClient.post()
                    .uri("/internal/auth/verify")
                    .header("X-Internal-Key", internalKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(credentials)
                    .retrieve()
                    .body(VerifiedUser.class);
        } catch (HttpClientErrorException.Unauthorized e) {
            throw new InvalidCredentialsException("Credenciais inválidas");
        } catch (RestClientException e) {
            throw new UserServiceUnavailableException("Serviço de usuários indisponível no momento", e);
        }
    }
}
