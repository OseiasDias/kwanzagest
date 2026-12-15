package com.kwanzagest.configuracoes.controller;

import com.kwanzagest.comum.dto.ApiResponse;
import com.kwanzagest.configuracoes.dto.request.UpdateSettingsRequest;
import com.kwanzagest.configuracoes.dto.response.SettingsResponse;
import com.kwanzagest.configuracoes.service.SettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Configurações", description = "Preferências gerais e de notificação do utilizador")
@RestController
@RequestMapping("/api/v1/settings")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class SettingsController {

    private final SettingsService settingsService;

    @Operation(summary = "Consultar configurações atuais")
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SettingsResponse>> getSettings() {
        return ResponseEntity.ok(ApiResponse.ok(settingsService.getCurrentSettings()));
    }

    @Operation(summary = "Atualizar configurações")
    @PutMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SettingsResponse>> updateSettings(
            @Valid @RequestBody UpdateSettingsRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Configurações atualizadas com sucesso",
                settingsService.updateSettings(request)));
    }
}