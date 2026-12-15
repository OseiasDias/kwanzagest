package com.kwanzagest.painel.service;

import com.kwanzagest.categoria.enums.CategoryType;
import com.kwanzagest.conta.entity.FinancialAccount;
import com.kwanzagest.conta.repository.FinancialAccountRepository;
import com.kwanzagest.meta.entity.SavingsGoal;
import com.kwanzagest.meta.enums.GoalStatus;
import com.kwanzagest.meta.repository.SavingsGoalRepository;
import com.kwanzagest.notificacao.enums.NotificationStatus;
import com.kwanzagest.notificacao.repository.NotificationRepository;
import com.kwanzagest.orcamento.entity.Budget;
import com.kwanzagest.orcamento.entity.BudgetCategory;
import com.kwanzagest.orcamento.enums.BudgetStatus;
import com.kwanzagest.orcamento.repository.BudgetCategoryRepository;
import com.kwanzagest.orcamento.repository.BudgetRepository;
import com.kwanzagest.painel.dto.response.DashboardResponse;
import com.kwanzagest.relatorio.dto.response.CategoryReportResponse;
import com.kwanzagest.relatorio.dto.response.IncomeExpenseReportResponse;
import com.kwanzagest.relatorio.service.ReportService;
import com.kwanzagest.transacao.enums.TransactionStatus;
import com.kwanzagest.transacao.enums.TransactionType;
import com.kwanzagest.transacao.repository.TransactionRepository;
import com.kwanzagest.utilizador.entity.User;
import com.kwanzagest.utilizador.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final TransactionRepository transactionRepository;
    private final FinancialAccountRepository accountRepository;
    private final SavingsGoalRepository goalRepository;
    private final BudgetRepository budgetRepository;
    private final BudgetCategoryRepository budgetCategoryRepository;
    private final NotificationRepository notificationRepository;
    private final ReportService reportService;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(LocalDate startDate, LocalDate endDate) {
        User user = getAuthenticatedUser();

        // Período padrão: mês atual
        LocalDate now = LocalDate.now();
        LocalDate effectiveEnd = (endDate != null) ? endDate : now;
        LocalDate effectiveStart = (startDate != null) ? startDate : effectiveEnd.withDayOfMonth(1);

        // ------------------------------------------------------------------
        // Indicadores principais
        // ------------------------------------------------------------------
        BigDecimal totalBalance = accountRepository
                .findAllByUserIdAndActiveTrue(user.getId()).stream()
                .filter(a -> "AOA".equals(a.getCurrency()))
                .map(FinancialAccount::getCurrentBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalIncome = transactionRepository.sumByTypeAndPeriod(
                user.getId(), TransactionType.INCOME, effectiveStart, effectiveEnd);

        BigDecimal totalExpense = transactionRepository.sumByTypeAndPeriod(
                user.getId(), TransactionType.EXPENSE, effectiveStart, effectiveEnd);

        BigDecimal monthlyBalance = totalIncome.subtract(totalExpense);

        List<SavingsGoal> activeGoalsList = goalRepository
                .findAllByUserIdAndStatus(user.getId(), GoalStatus.IN_PROGRESS);

        long activeGoals = activeGoalsList.size();

        BigDecimal totalSaved = goalRepository
                .findAllByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(SavingsGoal::getCurrentAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long unreadNotifications = notificationRepository
                .countByUserIdAndStatus(user.getId(), NotificationStatus.UNREAD);

        // ------------------------------------------------------------------
        // Gráficos
        // ------------------------------------------------------------------

        // 1. Receitas vs despesas por mês
        List<IncomeExpenseReportResponse.PeriodEntry> incomeVsExpense =
                reportService.getIncomeExpenses(effectiveStart, effectiveEnd, "MONTH").getEntries();

        // 2. Despesas por categoria
        CategoryReportResponse catReport = reportService.getByCategory(
                effectiveStart, effectiveEnd, CategoryType.EXPENSE);
        List<CategoryReportResponse.CategoryEntry> expensesByCategory = catReport.getEntries();

        // 3. Evolução do saldo financeiro (últimos 6 meses)
        List<DashboardResponse.BalanceEvolutionEntry> balanceEvolution =
                buildBalanceEvolution(user.getId(), effectiveEnd);

        // 4. Orçamentos ativos
        List<Budget> activeBudgets = budgetRepository
                .findAllByUserIdAndStatus(user.getId(), BudgetStatus.ACTIVE);

        List<DashboardResponse.BudgetUsageEntry> budgetUsage = new ArrayList<>();
        BigDecimal totalUsage = BigDecimal.ZERO;
        int budgetCount = 0;

        for (Budget b : activeBudgets) {
            BigDecimal spent = calculateBudgetSpent(user.getId(), b, effectiveStart, effectiveEnd);
            BigDecimal pct = calculatePercentage(spent, b.getAmountLimit());

            budgetUsage.add(DashboardResponse.BudgetUsageEntry.builder()
                    .budgetId(b.getId())
                    .budgetName(b.getName())
                    .amountLimit(b.getAmountLimit())
                    .totalSpent(spent)
                    .consumptionPercentage(pct)
                    .build());

            totalUsage = totalUsage.add(pct);
            budgetCount++;
        }

        BigDecimal budgetUsagePercentage = (budgetCount > 0)
                ? totalUsage.divide(BigDecimal.valueOf(budgetCount), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // 5. Progresso das metas
        List<DashboardResponse.GoalProgressEntry> goalProgress = activeGoalsList.stream()
                .map(g -> DashboardResponse.GoalProgressEntry.builder()
                        .goalId(g.getId())
                        .goalName(g.getName())
                        .targetAmount(g.getTargetAmount())
                        .currentAmount(g.getCurrentAmount())
                        .progressPercentage(calculatePercentage(g.getCurrentAmount(), g.getTargetAmount()))
                        .build())
                .toList();

        // 6. Distribuição financeira por conta
        List<DashboardResponse.AccountDistributionEntry> accountDistribution =
                buildAccountDistribution(user.getId(), totalBalance);

        return DashboardResponse.builder()
                .totalBalance(totalBalance)
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .monthlyBalance(monthlyBalance)
                .budgetUsagePercentage(budgetUsagePercentage)
                .activeGoals(activeGoals)
                .totalSaved(totalSaved)
                .unreadNotifications(unreadNotifications)
                .incomeVsExpenseByMonth(incomeVsExpense)
                .expensesByCategory(expensesByCategory)
                .balanceEvolution(balanceEvolution)
                .budgetUsage(budgetUsage)
                .goalProgress(goalProgress)
                .accountDistribution(accountDistribution)
                .build();
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------

    /**
     * Evolução do saldo consolidado nos últimos 6 meses.
     * Cálculo simplificado: saldo atual menos o net das transações seguintes (para trás).
     */
    private List<DashboardResponse.BalanceEvolutionEntry> buildBalanceEvolution(UUID userId, LocalDate referenceEnd) {
        List<DashboardResponse.BalanceEvolutionEntry> entries = new ArrayList<>();

        BigDecimal currentBalance = accountRepository
                .findAllByUserIdAndActiveTrue(userId).stream()
                .filter(a -> "AOA".equals(a.getCurrency()))
                .map(FinancialAccount::getCurrentBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        for (int i = 5; i >= 0; i--) {
            YearMonth ym = YearMonth.from(referenceEnd).minusMonths(i);
            LocalDate monthStart = ym.atDay(1);
            LocalDate monthEnd = ym.atEndOfMonth();

            BigDecimal income = transactionRepository.sumByTypeAndPeriod(
                    userId, TransactionType.INCOME, monthStart, monthEnd);
            BigDecimal expense = transactionRepository.sumByTypeAndPeriod(
                    userId, TransactionType.EXPENSE, monthStart, monthEnd);

            // Saldo no fim do mês = saldo atual - net das transações posteriores
            // Para simplificar, calculamos retroativamente:
            // saldo_no_fim_do_mes = currentBalance - (net de todos os meses depois deste)
            BigDecimal netAfter = BigDecimal.ZERO;
            for (int j = i - 1; j >= 0; j--) {
                YearMonth next = YearMonth.from(referenceEnd).minusMonths(j);
                LocalDate ns = next.atDay(1);
                LocalDate ne = next.atEndOfMonth();
                BigDecimal inc = transactionRepository.sumByTypeAndPeriod(
                        userId, TransactionType.INCOME, ns, ne);
                BigDecimal exp = transactionRepository.sumByTypeAndPeriod(
                        userId, TransactionType.EXPENSE, ns, ne);
                netAfter = netAfter.add(inc.subtract(exp));
            }

            BigDecimal balanceAtEnd = currentBalance.subtract(netAfter);

            entries.add(DashboardResponse.BalanceEvolutionEntry.builder()
                    .period(ym.format(DateTimeFormatter.ofPattern("yyyy-MM")))
                    .balance(balanceAtEnd)
                    .build());
        }

        return entries;
    }

    private BigDecimal calculateBudgetSpent(UUID userId, Budget budget,
                                            LocalDate periodStart, LocalDate periodEnd) {
        List<BudgetCategory> bcs = budgetCategoryRepository.findAllByBudgetId(budget.getId());

        LocalDate s = budget.getStartDate().isAfter(periodStart) ? budget.getStartDate() : periodStart;
        LocalDate e = budget.getEndDate().isBefore(periodEnd) ? budget.getEndDate() : periodEnd;

        if (s.isAfter(e)) {
            return BigDecimal.ZERO;
        }

        if (!bcs.isEmpty()) {
            return bcs.stream()
                    .map(bc -> transactionRepository.sumExpensesByCategoryAndPeriod(
                            userId, bc.getCategory().getId(), s, e))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        return transactionRepository.sumByTypeAndPeriod(userId, TransactionType.EXPENSE, s, e);
    }

    private List<DashboardResponse.AccountDistributionEntry> buildAccountDistribution(
            UUID userId, BigDecimal totalBalance) {
        List<FinancialAccount> accounts = accountRepository.findAllByUserIdAndActiveTrue(userId);

        return accounts.stream()
                .map(a -> DashboardResponse.AccountDistributionEntry.builder()
                        .accountId(a.getId())
                        .accountName(a.getName())
                        .accountType(a.getAccountType().name())
                        .currency(a.getCurrency())
                        .balance(a.getCurrentBalance())
                        .percentage("AOA".equals(a.getCurrency())
                                ? calculatePercentage(a.getCurrentBalance(), totalBalance)
                                : BigDecimal.ZERO)
                        .build())
                .toList();
    }

    private BigDecimal calculatePercentage(BigDecimal part, BigDecimal total) {
        if (total == null || total.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return part.multiply(BigDecimal.valueOf(100))
                .divide(total, 2, RoundingMode.HALF_UP);
    }

    private User getAuthenticatedUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email;
        if (principal instanceof UserDetails userDetails) {
            email = userDetails.getUsername();
        } else if (principal instanceof String s) {
            email = s;
        } else {
            throw new IllegalStateException("Utilizador autenticado não encontrado no contexto");
        }
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Utilizador não encontrado: " + email));
    }
}