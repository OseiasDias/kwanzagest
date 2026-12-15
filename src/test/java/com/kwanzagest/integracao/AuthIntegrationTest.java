package com.kwanzagest.integracao;

import com.kwanzagest.autenticacao.dto.request.LoginRequest;
import com.kwanzagest.autenticacao.dto.request.RegisterRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class AuthIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate rest;

    @Test
    void registerThenLogin_shouldWork() {
        RegisterRequest reg = RegisterRequest.builder()
                .fullName("Integração Teste")
                .email("integracao@kwanzagest.ao")
                .password("Kwanza2026!")
                .build();

        ResponseEntity<String> regResp = rest.postForEntity(
                "/api/v1/auth/register", reg, String.class);
        assertThat(regResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        LoginRequest login = LoginRequest.builder()
                .email("integracao@kwanzagest.ao")
                .password("Kwanza2026!")
                .build();
        ResponseEntity<String> loginResp = rest.postForEntity(
                "/api/v1/auth/login", login, String.class);
        assertThat(loginResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(loginResp.getBody()).contains("accessToken");
    }
}