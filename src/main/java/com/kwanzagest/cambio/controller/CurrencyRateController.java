package com.kwanzagest.cambio.controller;

import com.kwanzagest.cambio.dto.response.CurrencyRateResponse;
import com.kwanzagest.cambio.service.CurrencyRateService;
import com.kwanzagest.comum.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Tag(name = "Câmbios", description = "Taxas de câmbio entre moedas")
@RestController
@RequestMapping("/api/v1/currency-rates")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class CurrencyRateController {

    private final CurrencyRateService currencyRateService;

    @Operation(summary = "Consultar taxa de câmbio mais recente para um par de moedas")
    @GetMapping("/latest")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<CurrencyRateResponse>> latest(
            @RequestParam String base,
            @RequestParam String target,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(ApiResponse.ok(
                currencyRateService.getLatestRate(base, target, date)));
    }

    @Operation(summary = "Histórico de taxas de câmbio para um par de moedas")
    @GetMapping("/history")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<CurrencyRateResponse>>> history(
            @RequestParam String base,
            @RequestParam String target) {
        return ResponseEntity.ok(ApiResponse.ok(
                currencyRateService.getHistory(base, target)));
    }

    @Operation(summary = "Converter um valor entre duas moedas")
    @GetMapping("/convert")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<BigDecimal>> convert(
            @RequestParam String base,
            @RequestParam String target,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(ApiResponse.ok(
                currencyRateService.convert(base, target, amount, date)));
    }

    @Operation(summary = "Registar nova taxa de câmbio (apenas ADMIN)")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CurrencyRateResponse>> create(
            @RequestParam String base,
            @RequestParam String target,
            @RequestParam BigDecimal rate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate effectiveDate,
            @RequestParam(required = false) String source) {
        CurrencyRateResponse response = currencyRateService.create(base, target, rate, effectiveDate, source);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Taxa de câmbio registada com sucesso", response));
    }
}