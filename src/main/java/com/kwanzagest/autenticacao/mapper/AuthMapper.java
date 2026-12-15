package com.kwanzagest.autenticacao.mapper;

import com.kwanzagest.autenticacao.dto.response.AuthResponse;
import com.kwanzagest.autenticacao.dto.response.TokenResponse;
import com.kwanzagest.utilizador.entity.User;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {

    public AuthResponse toAuthResponse(User user, String accessToken, String refreshToken, long expiresIn) {
        return AuthResponse.builder()
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .tokens(TokenResponse.builder()
                        .accessToken(accessToken)
                        .refreshToken(refreshToken)
                        .tokenType("Bearer")
                        .expiresIn(expiresIn)
                        .build())
                .build();
    }
}