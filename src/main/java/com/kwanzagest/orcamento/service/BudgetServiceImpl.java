
package com.kwanzagest.orcamento.service;

import com.kwanzagest.categoria.entity.Category;
import com.kwanzagest.categoria.repository.CategoryRepository;
import com.kwanzagest.orcamento.dto.request.CreateBudgetRequest;
import com.kwanzagest.orcamento.dto.request.UpdateBudgetRequest;
import com.kwanzagest.orcamento.dto.response.BudgetResponse;
import com.kwanzagest.orcamento.entity.Budget;
import com.kwanzagest.orcamento.entity.BudgetAlert;
import com.kwanzagest.orcamento.entity.BudgetCategory;
import com.kwanzagest.orcamento.enums.AlertStatus;
import com.kwanzagest.orcamento.enums.BudgetStatus;
import com.kwanzagest.orcamento.mapper.BudgetMapper;
import com.kwanzagest.orcamento.repository.BudgetAlertRepository;
import com.kwanzagest.orcamento.repository.BudgetCategoryRepository;
import com.kwanzagest.orcamento.repository.BudgetRepository;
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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private static final BigDecimal[] DEFAULT_THRESHOLDS = {
            new BigDecimal("50"), new BigDecimal("80"), new BigDecimal("100"), new BigDecimal("120")
    };

    private final BudgetRepository budgetRepository;
    private final BudgetCategoryRepository budgetCategoryRepository;
    private final BudgetAlertRepository budgetAlertRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final BudgetMapper budgetMapper;

    // ------------------------------------------------------------------
    // CREATE
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public BudgetResponse create(CreateBudgetRequest request) {
        User user = getAuthenticatedUser();

        // Validar datas
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException("A data de fim não pode ser anterior à data de início");
        }

        // Validar nome único entre orçamentos ativos
        if (budgetRepository.existsByNameAndUserIdAndStatus(
                request.getName().trim(), user.getId(), BudgetStatus.ACTIVE)) {
            throw new IllegalArgumentException("Já existe um orçamento ativo com este nome");
        }

        Budget budget = budgetMapper.toEntity(request, user);
        Budget saved = budgetRepository.save(budget);

        // Associar categorias (se fornecidas)
        if (request.getCategories() != null) {
            for (CreateBudgetRequest.CategoryAllocation alloc : request.getCategories()) {
                Category category = categoryRepository
                        .findVisibleByIdForUser(alloc.getCategoryId(), user.getId())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Categoria não encontrada: " + alloc.getCategoryId()));

                BudgetCategory bc = BudgetCategory.builder()
                        .budget(saved)
                        .category(category)
                        .allocatedAmount(alloc.getAllocatedAmount())
                        .build();
                budgetCategoryRepository.save(bc);
            }
        }

        log.info("Orçamento '{}' criado (limite {} {})", saved.getName(), saved.getAmountLimit(), "AOA");
        return buildResponse(saved);
    }

    // ------------------------------------------------------------------
    // LIST
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public List<BudgetResponse> listAll() {
        User user = getAuthenticatedUser();
        return budgetRepository.findAllByUserIdOrderByStartDateDesc(user.getId()).stream()
                .map(this::buildResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BudgetResponse> listActive() {
        User user = getAuthenticatedUser();
        return budgetRepository.findActiveForToday(user.getId()).stream()
                .map(this::buildResponse)
                .toList();
    }

    // ------------------------------------------------------------------
    // GET BY ID
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public BudgetResponse getById(UUID id) {
        User user = getAuthenticatedUser();
        Budget budget = budgetRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Orçamento não encontrado"));
        return buildResponse(budget);
    }

    // ------------------------------------------------------------------
    // UPDATE
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public BudgetResponse update(UUID id, UpdateBudgetRequest request) {
        User user = getAuthenticatedUser();
        Budget budget = budgetRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Orçamento não encontrado"));

        if (budget.getStatus() != BudgetStatus.ACTIVE) {
            throw new IllegalStateException("Só é possível atualizar orçamentos ativos");
        }

        // Verificar unicidade do nome se estiver a mudar
        if (request.getName() != null
                && !request.getName().trim().equalsIgnoreCase(budget.getName())) {
            if (budgetRepository.existsByNameAndUserIdAndStatus(
                    request.getName().trim(), user.getId(), BudgetStatus.ACTIVE)) {
                throw new IllegalArgumentException("Já existe um orçamento ativo com este nome");
            }
        }

        budgetMapper.applyUpdate(budget, request);

        if (budget.getEndDate().isBefore(budget.getStartDate())) {
            throw new IllegalArgumentException("A data de fim não pode ser anterior à data de início");
        }

        Budget saved = budgetRepository.save(budget);

        // Se o request traz categorias, substituir
        if (request.getCategories() != null) {
            List<BudgetCategory> existing = budgetCategoryRepository.findAllByBudgetId(saved.getId());
            budgetCategoryRepository.deleteAll(existing);

            for (CreateBudgetRequest.CategoryAllocation alloc : request.getCategories()) {
                Category category = categoryRepository
                        .findVisibleByIdForUser(alloc.getCategoryId(), user.getId())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Categoria não encontrada: " + alloc.getCategoryId()));

                budgetCategoryRepository.save(BudgetCategory.builder()
                        .budget(saved)
                        .category(category)
                        .allocatedAmount(alloc.getAllocatedAmount())
                        .build());
            }
        }

        return buildResponse(saved);
    }

    // ------------------------------------------------------------------
    // CANCEL
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public void cancel(UUID id) {
        User user = getAuthenticatedUser();
        Budget budget = budgetRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Orçamento não encontrado"));

        if (budget.getStatus() == BudgetStatus.CANCELLED) {
            throw new IllegalStateException("Orçamento já está cancelado");
        }

        budget.setStatus(BudgetStatus.CANCELLED);
        budgetRepository.save(budget);
        log.info("Orçamento '{}' cancelado", budget.getName());
    }

    // ------------------------------------------------------------------
    // EVALUATE ALERTS (RN05)
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public void evaluateAndGenerateAlerts(UUID budgetId) {
        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new IllegalArgumentException("Orçamento não encontrado"));

        if (budget.getStatus() != BudgetStatus.ACTIVE) {
            return;
        }

        BigDecimal totalSpent = calculateTotalSpent(budget);
        BigDecimal consumption = calculatePercentage(totalSpent, budget.getAmountLimit());

        // Limiares configuráveis: incluir o do orçamento + os padrão
        List<BigDecimal> thresholds = new ArrayList<>(List.of(DEFAULT_THRESHOLDS));
        if (budget.getAlertThreshold() != null
                && !thresholds.contains(budget.getAlertThreshold())) {
            thresholds.add(budget.getAlertThreshold());
        }

        for (BigDecimal threshold : thresholds) {
            if (consumption.compareTo(threshold) >= 0) {
                if (!budgetAlertRepository.existsByBudgetIdAndThreshold(budget.getId(), threshold)) {
                    BudgetAlert alert = BudgetAlert.builder()
                            .budget(budget)
                            .user(budget.getUser())
                            .thresholdPercentage(threshold)
                            .currentSpent(totalSpent)
                            .status(AlertStatus.PENDING)
                            .build();
                    budgetAlertRepository.save(alert);
                    log.info("Alerta de orçamento gerado: '{}' atingiu {}% (limite {}%)",
                            budget.getName(), consumption, threshold);
                }
            }
        }

        // Se ultrapassou 100% do limite, atualizar estado para COMPLETED
        if (consumption.compareTo(BigDecimal.valueOf(100)) >= 0
                && budget.getStatus() == BudgetStatus.ACTIVE) {
            budget.setStatus(BudgetStatus.COMPLETED);
            budgetRepository.save(budget);
        }
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------
    private BudgetResponse buildResponse(Budget budget) {
        BigDecimal totalSpent = calculateTotalSpent(budget);

        List<BudgetCategory> bcs = budgetCategoryRepository.findAllByBudgetId(budget.getId());
        List<BudgetResponse.CategoryAllocationResponse> catResponses = bcs.stream()
                .map(bc -> {
                    BigDecimal spent = transactionRepository.sumExpensesByCategoryAndPeriod(
                            budget.getUser().getId(),
                            bc.getCategory().getId(),
                            budget.getStartDate(),
                            budget.getEndDate());
                    return budgetMapper.toCategoryResponse(bc, spent);
                })
                .toList();

        return budgetMapper.toResponse(budget, totalSpent, catResponses);
    }

    private BigDecimal calculateTotalSpent(Budget budget) {
        List<BudgetCategory> bcs = budgetCategoryRepository.findAllByBudgetId(budget.getId());

        // Se o orçamento tem categorias associadas, somar apenas essas
        if (!bcs.isEmpty()) {
            return bcs.stream()
                    .map(bc -> transactionRepository.sumExpensesByCategoryAndPeriod(
                            budget.getUser().getId(),
                            bc.getCategory().getId(),
                            budget.getStartDate(),
                            budget.getEndDate()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        // Orçamento global: somar todas as despesas do período
        return transactionRepository.sumByTypeAndPeriod(
                budget.getUser().getId(),
                TransactionType.EXPENSE,
                budget.getStartDate(),
                budget.getEndDate());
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