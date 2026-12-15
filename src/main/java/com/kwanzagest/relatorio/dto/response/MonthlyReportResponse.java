package com.kwanzagest.relatorio.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MonthlyReportResponse {

    private int year;
    private int month;

    // Resumo do mês
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal netBalance;

    // Comparação com o mês anterior
    private BigDecimal previousIncome;
    private BigDecimal previousExpense;
    private BigDecimal incomeChangePercentage;
    private BigDecimal expenseChangePercentage;

    // Top categorias de despesa
    private List<CategoryReportResponse.CategoryEntry> topExpenseCategories;

    // Orçamentos do mês
    private List<BudgetSummary> budgets;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BudgetSummary {
        private String budgetName;
        private BigDecimal amountLimit;
        private BigDecimal totalSpent;
        private BigDecimal consumptionPercentage;
    }
}