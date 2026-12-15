package com.kwanzagest.relatorio.controller;

import com.kwanzagest.categoria.enums.CategoryType;
import com.kwanzagest.comum.dto.ApiResponse;
import com.kwanzagest.relatorio.dto.response.CategoryReportResponse;
import com.kwanzagest.relatorio.dto.response.IncomeExpenseReportResponse;
import com.kwanzagest.relatorio.dto.response.MonthlyReportResponse;
import com.kwanzagest.relatorio.dto.response.SummaryReportResponse;
import com.kwanzagest.relatorio.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Tag(name = "Relatórios", description = "Relatórios financeiros agregados")
@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class ReportController {

    private final ReportService reportService;

    @Operation(summary = "Resumo financeiro do período (receitas, despesas, saldo, contas)")
    @GetMapping("/summary")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SummaryReportResponse>> summary(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        LocalDate[] range = resolveRange(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.ok(
                reportService.getSummary(range[0], range[1])));
    }

    @Operation(summary = "Receitas vs despesas agrupadas por período (DAY, WEEK, MONTH, YEAR)")
    @GetMapping("/income-expenses")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<IncomeExpenseReportResponse>> incomeExpenses(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "MONTH") String groupBy) {

        LocalDate[] range = resolveRange(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.ok(
                reportService.getIncomeExpenses(range[0], range[1], groupBy)));
    }

    @Operation(summary = "Despesas (ou receitas) agrupadas por categoria")
    @GetMapping("/categories")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<CategoryReportResponse>> byCategory(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) CategoryType type) {

        LocalDate[] range = resolveRange(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.ok(
                reportService.getByCategory(range[0], range[1], type)));
    }

    @Operation(summary = "Relatório mensal detalhado com comparação ao mês anterior")
    @GetMapping("/monthly")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<MonthlyReportResponse>> monthly(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {

        LocalDate now = LocalDate.now();
        int y = (year != null) ? year : now.getYear();
        int m = (month != null) ? month : now.getMonthValue();
        return ResponseEntity.ok(ApiResponse.ok(reportService.getMonthlyReport(y, m)));
    }

    // ------------------------------------------------------------------
    // Resolução de datas padrão
    // ------------------------------------------------------------------
    private LocalDate[] resolveRange(LocalDate start, LocalDate end) {
        LocalDate now = LocalDate.now();
        LocalDate effectiveEnd = (end != null) ? end : now;
        LocalDate effectiveStart = (start != null) ? start : effectiveEnd.withDayOfMonth(1);
        return new LocalDate[]{effectiveStart, effectiveEnd};
    }
}