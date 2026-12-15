package com.kwanzagest.meta.controller;

import com.kwanzagest.comum.dto.ApiResponse;
import com.kwanzagest.meta.dto.request.CreateContributionRequest;
import com.kwanzagest.meta.dto.request.CreateGoalRequest;
import com.kwanzagest.meta.dto.response.ContributionResponse;
import com.kwanzagest.meta.dto.response.GoalResponse;
import com.kwanzagest.meta.enums.GoalStatus;
import com.kwanzagest.meta.service.SavingsGoalService;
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

@Tag(name = "Metas Financeiras", description = "Gestão de metas de poupança e contribuições")
@RestController
@RequestMapping("/api/v1/goals")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class SavingsGoalController {

    private final SavingsGoalService goalService;

    @Operation(summary = "Criar nova meta financeira")
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<GoalResponse>> create(
            @Valid @RequestBody CreateGoalRequest request) {
        GoalResponse response = goalService.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Meta criada com sucesso", response));
    }

    @Operation(summary = "Listar metas do utilizador (filtro opcional por status)")
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<GoalResponse>>> listAll(
            @RequestParam(required = false) GoalStatus status) {
        return ResponseEntity.ok(ApiResponse.ok(goalService.listAll(status)));
    }

    @Operation(summary = "Consultar meta por ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<GoalResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(goalService.getById(id)));
    }

    @Operation(summary = "Adicionar contribuição para a meta (debita da conta de origem)")
    @PostMapping("/{id}/contributions")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ContributionResponse>> addContribution(
            @PathVariable UUID id,
            @Valid @RequestBody CreateContributionRequest request) {
        ContributionResponse response = goalService.addContribution(id, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Contribuição registada com sucesso", response));
    }

    @Operation(summary = "Listar contribuições de uma meta")
    @GetMapping("/{id}/contributions")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ContributionResponse>>> listContributions(
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(goalService.listContributions(id)));
    }

    @Operation(summary = "Marcar meta como concluída manualmente")
    @PatchMapping("/{id}/complete")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<GoalResponse>> complete(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Meta concluída com sucesso",
                goalService.complete(id)));
    }

    @Operation(summary = "Cancelar meta")
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<GoalResponse>> cancel(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Meta cancelada com sucesso",
                goalService.cancel(id)));
    }
}