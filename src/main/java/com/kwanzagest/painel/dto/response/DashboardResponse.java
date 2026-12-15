package com.kwanzagest.painel.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.kwanzagest.relatorio.dto.response.CategoryReportResponse;
import com.kwanzagest.relatorio.dto.response.IncomeExpenseReportResponse;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DashboardResponse {

    // ------------------------------------------------------------------
    // Indicadores principais
    // ------------------------------------------------------------------
    private BigDecimal totalBalance;         // saldo consolidado das contas (AOA)
    private BigDecimal totalIncome;          // receitas do período
    private BigDecimal totalExpense;         // despesas do período
    private BigDecimal monthlyBalance;       // receitas - despesas
    private BigDecimal budgetUsagePercentage; // % média dos orçamentos ativos
    private long activeGoals;                // metas em progresso
    private BigDecimal totalSaved;           // total acumulado nas metas
    private long unreadNotifications;        // notificações não lidas

    // ------------------------------------------------------------------
    // Gráficos
    // ------------------------------------------------------------------
    private List<IncomeExpenseReportResponse.PeriodEntry> incomeVsExpenseByMonth;
    private List<CategoryReportResponse.CategoryEntry> expensesByCategory;
    private List<BalanceEvolutionEntry> balanceEvolution;
    private List<BudgetUsageEntry> budgetUsage;
    private List<GoalProgressEntry> goalProgress;
    private List<AccountDistributionEntry> accountDistribution;

    // ------------------------------------------------------------------
    // Entradas dos gráficos
    // ------------------------------------------------------------------
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BalanceEvolutionEntry {
        private String period;      // ex.: "2025-12"
        private BigDecimal balance; // saldo consolidado no fim do período
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BudgetUsageEntry {
        private UUID budgetId;
        private String budgetName;
        private BigDecimal amountLimit;
        private BigDecimal totalSpent;
        private BigDecimal consumptionPercentage;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class GoalProgressEntry {
        private UUID goalId;
        private String goalName;
        private BigDecimal targetAmount;
        private BigDecimal currentAmount;
        private BigDecimal progressPercentage;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AccountDistributionEntry {
        private UUID accountId;
        private String accountName;
        private String accountType;
        private String currency;
        private BigDecimal balance;
        private BigDecimal percentage; // do total consolidado (só AOA)
    }
}