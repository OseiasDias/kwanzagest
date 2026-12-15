package com.kwanzagest.orcamento.controller;

import com.kwanzagest.comum.dto.ApiResponse;
import com.kwanzagest.orcamento.dto.request.CreateBudgetRequest;
import com.kwanzagest.orcamento.dto.request.UpdateBudgetRequest;
import com.kwanzagest.orcamento.dto.response.BudgetResponse;
import com.kwanzagest.orcamento.service.BudgetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Orçamentos", description = "Gestão de orçamentos e alertas financeiros")
@RestController
@RequestMapping("/api/v1/budgets")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class BudgetController {

    private final BudgetService budgetService;

    @Operation(summary = "Criar novo orçamento")
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<BudgetResponse>> create(
            @Valid @RequestBody CreateBudgetRequest request) {
        BudgetResponse response = budgetService.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Orçamento criado com sucesso", response));
    }

    @Operation(summary = "Listar todos os orçamentos do utilizador")
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<BudgetResponse>>> listAll() {
        return ResponseEntity.ok(ApiResponse.ok(budgetService.listAll()));
    }

    @Operation(summary = "Listar apenas orçamentos ativos para a data atual")
    @GetMapping("/active")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<BudgetResponse>>> listActive() {
        return ResponseEntity.ok(ApiResponse.ok(budgetService.listActive()));
    }

    @Operation(summary = "Consultar orçamento por ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<BudgetResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(budgetService.getById(id)));
    }

    @Operation(summary = "Atualizar orçamento")
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<BudgetResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateBudgetRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Orçamento atualizado com sucesso",
                budgetService.update(id, request)));
    }

    @Operation(summary = "Cancelar orçamento")
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> cancel(@PathVariable UUID id) {
        budgetService.cancel(id);
        return ResponseEntity.ok(ApiResponse.ok("Orçamento cancelado com sucesso", null));
    }
}