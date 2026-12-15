package com.kwanzagest.transferencia.controller;

import com.kwanzagest.comum.dto.ApiResponse;
import com.kwanzagest.comum.dto.PageResponse;
import com.kwanzagest.transferencia.dto.request.CreateTransferRequest;
import com.kwanzagest.transferencia.dto.response.TransferResponse;
import com.kwanzagest.transferencia.enums.TransferStatus;
import com.kwanzagest.transferencia.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@Tag(name = "Transferências", description = "Transferências entre contas do mesmo utilizador")
@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class TransferController {

    private final TransferService transferService;

    @Operation(summary = "Criar nova transferência entre contas")
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<TransferResponse>> create(
            @Valid @RequestBody CreateTransferRequest request) {
        TransferResponse response = transferService.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Transferência criada com sucesso", response));
    }

    @Operation(summary = "Listar transferências com filtros e paginação")
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<PageResponse<TransferResponse>>> list(
            @RequestParam(required = false) UUID accountId,
            @RequestParam(required = false) TransferStatus status,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            @PageableDefault(size = 20, sort = "transferDate", direction = Sort.Direction.DESC)
            Pageable pageable) {

        PageResponse<TransferResponse> page = transferService.list(
                accountId, status, startDate, endDate, pageable);
        return ResponseEntity.ok(ApiResponse.ok(page));
    }

    @Operation(summary = "Consultar transferência por ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<TransferResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(transferService.getById(id)));
    }

    @Operation(summary = "Cancelar transferência (reverte saldos)")
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> cancel(@PathVariable UUID id) {
        transferService.cancel(id);
        return ResponseEntity.ok(ApiResponse.ok("Transferência cancelada com sucesso", null));
    }
}