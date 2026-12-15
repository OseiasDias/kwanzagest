package com.kwanzagest.autenticacao.controller;

import com.kwanzagest.autenticacao.dto.request.ForgotPasswordRequest;
import com.kwanzagest.autenticacao.dto.request.LoginRequest;
import com.kwanzagest.autenticacao.dto.request.LogoutRequest;
import com.kwanzagest.autenticacao.dto.request.RefreshTokenRequest;
import com.kwanzagest.autenticacao.dto.request.RegisterRequest;
import com.kwanzagest.autenticacao.dto.request.ResetPasswordRequest;
import com.kwanzagest.autenticacao.dto.response.AuthResponse;
import com.kwanzagest.autenticacao.service.AuthService;
import com.kwanzagest.comum.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Autenticação", description = "Registo, login, refresh, logout e recuperação de password")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Registar novo utilizador")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Utilizador registado com sucesso", response));
    }

    @Operation(summary = "Autenticar utilizador")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.ok("Login efetuado com sucesso", response));
    }

    @Operation(summary = "Renovar access token com refresh token")
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        AuthResponse response = authService.refresh(request);
        return ResponseEntity.ok(ApiResponse.ok("Token renovado com sucesso", response));
    }

    @Operation(summary = "Terminar sessão (revogar refresh token)")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@Valid @RequestBody LogoutRequest request) {
        authService.logout(RefreshTokenRequest.builder()
                .refreshToken(request.getRefreshToken())
                .build());
        return ResponseEntity.ok(ApiResponse.ok("Sessão terminada com sucesso", null));
    }

    @Operation(summary = "Solicitar recuperação de password")
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request.getEmail());
        return ResponseEntity.ok(ApiResponse.ok(
                "Se o email existir, receberá instruções para redefinir a password", null));
    }

    @Operation(summary = "Redefinir password com token")
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request.getToken(), request.getNewPassword());
        return ResponseEntity.ok(ApiResponse.ok("Password redefinida com sucesso", null));
    }
}