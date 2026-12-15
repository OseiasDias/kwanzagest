package com.kwanzagest.relatorio.service;

import com.kwanzagest.relatorio.dto.response.CategoryReportResponse;
import com.kwanzagest.relatorio.dto.response.IncomeExpenseReportResponse;
import com.kwanzagest.relatorio.dto.response.MonthlyReportResponse;
import com.kwanzagest.relatorio.dto.response.SummaryReportResponse;
import com.kwanzagest.categoria.enums.CategoryType;

import java.time.LocalDate;

public interface ReportService {

    SummaryReportResponse getSummary(LocalDate startDate, LocalDate endDate);

    IncomeExpenseReportResponse getIncomeExpenses(LocalDate startDate, LocalDate endDate, String groupBy);

    CategoryReportResponse getByCategory(LocalDate startDate, LocalDate endDate, CategoryType type);

    MonthlyReportResponse getMonthlyReport(int year, int month);
}