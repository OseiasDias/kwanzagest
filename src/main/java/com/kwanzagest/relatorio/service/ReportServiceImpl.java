package com.kwanzagest.relatorio.service;

import com.kwanzagest.categoria.entity.Category;
import com.kwanzagest.categoria.enums.CategoryType;
import com.kwanzagest.conta.entity.FinancialAccount;
import com.kwanzagest.conta.repository.FinancialAccountRepository;
import com.kwanzagest.meta.enums.GoalStatus;
import com.kwanzagest.meta.repository.SavingsGoalRepository;
import com.kwanzagest.orcamento.entity.Budget;
import com.kwanzagest.orcamento.entity.BudgetCategory;
import com.kwanzagest.orcamento.enums.BudgetStatus;
import com.kwanzagest.orcamento.repository.BudgetCategoryRepository;
import com.kwanzagest.orcamento.repository.BudgetRepository;
import com.kwanzagest.relatorio.dto.response.CategoryReportResponse;
import com.kwanzagest.relatorio.dto.response.IncomeExpenseReportResponse;
import com.kwanzagest.relatorio.dto.response.MonthlyReportResponse;
import com.kwanzagest.relatorio.dto.response.SummaryReportResponse;
import com.kwanzagest.transacao.entity.Transaction;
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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.IsoFields;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final TransactionRepository transactionRepository;
    private final FinancialAccountRepository accountRepository;
    private final SavingsGoalRepository goalRepository;
    private final BudgetRepository budgetRepository;
    private final BudgetCategoryRepository budgetCategoryRepository;
    private final UserRepository userRepository;

    // ------------------------------------------------------------------
    // SUMMARY
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public SummaryReportResponse getSummary(LocalDate startDate, LocalDate endDate) {
        User user = getAuthenticatedUser();

        BigDecimal income = transactionRepository.sumByTypeAndPeriod(
                user.getId(), TransactionType.INCOME, startDate, endDate);
        BigDecimal expense = transactionRepository.sumByTypeAndPeriod(
                user.getId(), TransactionType.EXPENSE, startDate, endDate);

        BigDecimal consolidated = accountRepository
                .findAllByUserIdAndActiveTrue(user.getId()).stream()
                .filter(a -> "AOA".equals(a.getCurrency()))
                .map(FinancialAccount::getCurrentBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long activeGoals = goalRepository
                .findAllByUserIdAndStatus(user.getId(), GoalStatus.IN_PROGRESS).size();

                long totalTransactions = transactionRepository
                .countNonCancelledByPeriod(user.getId(), startDate, endDate);

        long totalAccounts = accountRepository
                .findAllByUserIdAndActiveTrue(user.getId()).size();

        return SummaryReportResponse.builder()
                .startDate(startDate)
                .endDate(endDate)
                .totalIncome(income)
                .totalExpense(expense)
                .netBalance(income.subtract(expense))
                .consolidatedBalance(consolidated)
                .totalTransactions(totalTransactions)
                .totalAccounts(totalAccounts)
                .activeGoals(activeGoals)
                .build();
    }

    // ------------------------------------------------------------------
    // INCOME vs EXPENSE (agrupado por período)
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public IncomeExpenseReportResponse getIncomeExpenses(LocalDate startDate,
                                                         LocalDate endDate,
                                                         String groupBy) {
        User user = getAuthenticatedUser();
        String group = (groupBy == null || groupBy.isBlank()) ? "MONTH" : groupBy.toUpperCase();

               List<Transaction> transactions = transactionRepository
                .search(user.getId(), null, null, null, null, startDate, endDate,
                        org.springframework.data.domain.PageRequest.of(0, Integer.MAX_VALUE))
                .getContent()
                .stream()
                .filter(t -> t.getStatus() != TransactionStatus.CANCELLED)
                .toList();

        Map<String, List<Transaction>> grouped = transactions.stream()
                .collect(Collectors.groupingBy(t -> groupKey(t.getTransactionDate(), group)));

        List<IncomeExpenseReportResponse.PeriodEntry> entries = grouped.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> {
                    List<Transaction> list = e.getValue();
                    BigDecimal inc = list.stream()
                            .filter(t -> t.getType() == TransactionType.INCOME)
                            .map(Transaction::getAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal exp = list.stream()
                            .filter(t -> t.getType() == TransactionType.EXPENSE)
                            .map(Transaction::getAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return IncomeExpenseReportResponse.PeriodEntry.builder()
                            .period(e.getKey())
                            .income(inc)
                            .expense(exp)
                            .net(inc.subtract(exp))
                            .transactionCount(list.size())
                            .build();
                })
                .toList();

        return IncomeExpenseReportResponse.builder()
                .groupBy(group)
                .entries(entries)
                .build();
    }

    // ------------------------------------------------------------------
    // CATEGORY REPORT
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public CategoryReportResponse getByCategory(LocalDate startDate,
                                                LocalDate endDate,
                                                CategoryType type) {
        User user = getAuthenticatedUser();
        CategoryType effectiveType = (type == null) ? CategoryType.EXPENSE : type;

              List<Transaction> transactions = transactionRepository
                .search(user.getId(), null, null,
                        effectiveType == CategoryType.EXPENSE
                                ? TransactionType.EXPENSE : TransactionType.INCOME,
                        null, startDate, endDate,
                        org.springframework.data.domain.PageRequest.of(0, Integer.MAX_VALUE))
                .getContent()
                .stream()
                .filter(t -> t.getStatus() != TransactionStatus.CANCELLED)
                .toList();

        BigDecimal total = transactions.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<Category, List<Transaction>> byCategory = transactions.stream()
                .collect(Collectors.groupingBy(Transaction::getCategory));

        List<CategoryReportResponse.CategoryEntry> entries = byCategory.entrySet().stream()
                .map(e -> {
                    Category c = e.getKey();
                    BigDecimal amount = e.getValue().stream()
                            .map(Transaction::getAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return CategoryReportResponse.CategoryEntry.builder()
                            .categoryId(c.getId())
                            .categoryName(c.getName())
                            .color(c.getColor())
                            .icon(c.getIcon())
                            .amount(amount)
                            .percentage(calculatePercentage(amount, total))
                            .transactionCount(e.getValue().size())
                            .build();
                })
                .sorted(Comparator.comparing(CategoryReportResponse.CategoryEntry::getAmount).reversed())
                .toList();

        return CategoryReportResponse.builder()
                .type(effectiveType)
                .total(total)
                .entries(entries)
                .build();
    }

    // ------------------------------------------------------------------
    // MONTHLY REPORT
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public MonthlyReportResponse getMonthlyReport(int year, int month) {
        User user = getAuthenticatedUser();

        LocalDate monthStart = LocalDate.of(year, month, 1);
        LocalDate monthEnd = monthStart.withDayOfMonth(monthStart.lengthOfMonth());

        LocalDate prevStart = monthStart.minusMonths(1);
        LocalDate prevEnd = prevStart.withDayOfMonth(prevStart.lengthOfMonth());

        BigDecimal income = transactionRepository.sumByTypeAndPeriod(
                user.getId(), TransactionType.INCOME, monthStart, monthEnd);
        BigDecimal expense = transactionRepository.sumByTypeAndPeriod(
                user.getId(), TransactionType.EXPENSE, monthStart, monthEnd);

        BigDecimal prevIncome = transactionRepository.sumByTypeAndPeriod(
                user.getId(), TransactionType.INCOME, prevStart, prevEnd);
        BigDecimal prevExpense = transactionRepository.sumByTypeAndPeriod(
                user.getId(), TransactionType.EXPENSE, prevStart, prevEnd);

        // Top 5 categorias de despesa
        CategoryReportResponse catReport = getByCategory(monthStart, monthEnd, CategoryType.EXPENSE);
        List<CategoryReportResponse.CategoryEntry> topExpenses = catReport.getEntries().stream()
                .limit(5)
                .toList();

        // Orçamentos ativos que cobrem o mês
        List<Budget> activeBudgets = budgetRepository.findAllByUserIdAndStatus(
                user.getId(), BudgetStatus.ACTIVE);

        List<MonthlyReportResponse.BudgetSummary> budgetSummaries = activeBudgets.stream()
                .filter(b -> !b.getEndDate().isBefore(monthStart) && !b.getStartDate().isAfter(monthEnd))
                .map(b -> {
                    List<BudgetCategory> bcs = budgetCategoryRepository.findAllByBudgetId(b.getId());
                    BigDecimal spent;
                    if (!bcs.isEmpty()) {
                        spent = bcs.stream()
                                .map(bc -> transactionRepository.sumExpensesByCategoryAndPeriod(
                                        user.getId(), bc.getCategory().getId(), monthStart, monthEnd))
                                .reduce(BigDecimal.ZERO, BigDecimal::add);
                    } else {
                        spent = transactionRepository.sumByTypeAndPeriod(
                                user.getId(), TransactionType.EXPENSE, monthStart, monthEnd);
                    }
                    return MonthlyReportResponse.BudgetSummary.builder()
                            .budgetName(b.getName())
                            .amountLimit(b.getAmountLimit())
                            .totalSpent(spent)
                            .consumptionPercentage(calculatePercentage(spent, b.getAmountLimit()))
                            .build();
                })
                .toList();

        return MonthlyReportResponse.builder()
                .year(year)
                .month(month)
                .totalIncome(income)
                .totalExpense(expense)
                .netBalance(income.subtract(expense))
                .previousIncome(prevIncome)
                .previousExpense(prevExpense)
                .incomeChangePercentage(calculateChange(income, prevIncome))
                .expenseChangePercentage(calculateChange(expense, prevExpense))
                .topExpenseCategories(topExpenses)
                .budgets(budgetSummaries)
                .build();
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------
    private String groupKey(LocalDate date, String group) {
        return switch (group) {
            case "DAY" -> date.format(DateTimeFormatter.ISO_DATE);
            case "WEEK" -> {
                int week = date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
                int year = date.get(IsoFields.WEEK_BASED_YEAR);
                yield String.format("%d-W%02d", year, week);
            }
            case "YEAR" -> String.valueOf(date.getYear());
            default -> date.format(DateTimeFormatter.ofPattern("yyyy-MM")); // MONTH
        };
    }

    private BigDecimal calculatePercentage(BigDecimal part, BigDecimal total) {
        if (total == null || total.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return part.multiply(BigDecimal.valueOf(100))
                .divide(total, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateChange(BigDecimal current, BigDecimal previous) {
        if (previous == null || previous.compareTo(BigDecimal.ZERO) == 0) {
            return current.compareTo(BigDecimal.ZERO) == 0
                    ? BigDecimal.ZERO : BigDecimal.valueOf(100);
        }
        return current.subtract(previous)
                .multiply(BigDecimal.valueOf(100))
                .divide(previous, 2, RoundingMode.HALF_UP);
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