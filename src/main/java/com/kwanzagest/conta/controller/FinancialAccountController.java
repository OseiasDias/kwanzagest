package com.kwanzagest.conta.controller;

import com.kwanzagest.comum.dto.ApiResponse;
import com.kwanzagest.conta.dto.request.CreateAccountRequest;
import com.kwanzagest.conta.dto.request.UpdateAccountRequest;
import com.kwanzagest.conta.dto.response.AccountResponse;
import com.kwanzagest.conta.service.FinancialAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Tag(name = "Contas Financeiras", description = "Gestão de contas financeiras do utilizador")
@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class FinancialAccountController {

    private final FinancialAccountService accountService;

    @Operation(summary = "Criar nova conta financeira")
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<AccountResponse>> create(
            @Valid @RequestBody CreateAccountRequest request) {
        AccountResponse response = accountService.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Conta criada com sucesso", response));
    }

    @Operation(summary = "Listar contas ativas do utilizador")
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<AccountResponse>>> listAll() {
        return ResponseEntity.ok(ApiResponse.ok(accountService.listAll()));
    }

    @Operation(summary = "Consultar conta por ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<AccountResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(accountService.getById(id)));
    }

    @Operation(summary = "Atualizar conta")
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<AccountResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAccountRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Conta atualizada com sucesso",
                accountService.update(id, request)));
    }

    @Operation(summary = "Desativar conta (soft delete)")
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> deactivate(@PathVariable UUID id) {
        accountService.deactivate(id);
        return ResponseEntity.ok(ApiResponse.ok("Conta desativada com sucesso", null));
    }

    @Operation(summary = "Consultar saldo consolidado (moeda AOA)")
    @GetMapping("/balance")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<BigDecimal>> consolidatedBalance() {
        return ResponseEntity.ok(ApiResponse.ok(accountService.getConsolidatedBalance()));
    }
}