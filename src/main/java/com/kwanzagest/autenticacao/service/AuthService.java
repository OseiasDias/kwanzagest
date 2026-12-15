package com.kwanzagest.autenticacao.service;

import com.kwanzagest.autenticacao.dto.request.LoginRequest;
import com.kwanzagest.autenticacao.dto.request.RefreshTokenRequest;
import com.kwanzagest.autenticacao.dto.request.RegisterRequest;
import com.kwanzagest.autenticacao.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refresh(RefreshTokenRequest request);

    void logout(RefreshTokenRequest request);

    void forgotPassword(String email);

    void resetPassword(String token, String newPassword);
}