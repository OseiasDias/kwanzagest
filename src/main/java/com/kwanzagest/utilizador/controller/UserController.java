package com.kwanzagest.utilizador.controller;

import com.kwanzagest.comum.dto.ApiResponse;
import com.kwanzagest.utilizador.dto.request.UpdateUserRequest;
import com.kwanzagest.utilizador.dto.response.UserResponse;
import com.kwanzagest.utilizador.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Utilizadores", description = "Gestão do perfil do utilizador autenticado")
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Consultar perfil do utilizador autenticado")
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser() {
        return ResponseEntity.ok(ApiResponse.ok(userService.getCurrentUser()));
    }

    @Operation(summary = "Atualizar perfil do utilizador autenticado")
    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserResponse>> updateCurrentUser(
            @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Perfil atualizado com sucesso",
                userService.updateCurrentUser(request)));
    }

    @Operation(summary = "Desativar conta do utilizador autenticado")
    @DeleteMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> deactivateCurrentUser() {
        userService.deactivateCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Conta desativada com sucesso", null));
    }
}