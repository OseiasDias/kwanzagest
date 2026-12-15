package com.kwanzagest.orcamento.mapper;

import com.kwanzagest.orcamento.dto.request.CreateBudgetRequest;
import com.kwanzagest.orcamento.dto.request.UpdateBudgetRequest;
import com.kwanzagest.orcamento.dto.response.BudgetResponse;
import com.kwanzagest.orcamento.entity.Budget;
import com.kwanzagest.orcamento.entity.BudgetCategory;
import com.kwanzagest.orcamento.enums.BudgetStatus;
import com.kwanzagest.utilizador.entity.User;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Component
public class BudgetMapper {

    public Budget toEntity(CreateBudgetRequest request, User user) {
        return Budget.builder()
                .user(user)
                .name(request.getName().trim())
                .amountLimit(request.getAmountLimit())
                .period(request.getPeriod())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .alertThreshold(request.getAlertThreshold() != null
                        ? request.getAlertThreshold() : new BigDecimal("80.00"))
                .status(BudgetStatus.ACTIVE)
                .build();
    }

    public BudgetResponse toResponse(Budget budget,
                                     BigDecimal totalSpent,
                                     List<BudgetResponse.CategoryAllocationResponse> categoryResponses) {
        BigDecimal remaining = budget.getAmountLimit().subtract(totalSpent);
        BigDecimal consumption = calculatePercentage(totalSpent, budget.getAmountLimit());

        return BudgetResponse.builder()
                .id(budget.getId())
                .name(budget.getName())
                .amountLimit(budget.getAmountLimit())
                .period(budget.getPeriod())
                .startDate(budget.getStartDate())
                .endDate(budget.getEndDate())
                .alertThreshold(budget.getAlertThreshold())
                .status(budget.getStatus())
                .totalSpent(totalSpent)
                .remainingAmount(remaining)
                .consumptionPercentage(consumption)
                .categories(categoryResponses)
                .createdAt(budget.getCreatedAt())
                .updatedAt(budget.getUpdatedAt())
                .build();
    }

    public BudgetResponse.CategoryAllocationResponse toCategoryResponse(BudgetCategory bc,
                                                                        BigDecimal spent) {
        return BudgetResponse.CategoryAllocationResponse.builder()
                .categoryId(bc.getCategory().getId())
                .categoryName(bc.getCategory().getName())
                .allocatedAmount(bc.getAllocatedAmount())
                .spentAmount(spent)
                .consumptionPercentage(calculatePercentage(spent, bc.getAllocatedAmount()))
                .build();
    }

    public void applyUpdate(Budget budget, UpdateBudgetRequest request) {
        if (request.getName() != null) {
            budget.setName(request.getName().trim());
        }
        if (request.getAmountLimit() != null) {
            budget.setAmountLimit(request.getAmountLimit());
        }
        if (request.getStartDate() != null) {
            budget.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            budget.setEndDate(request.getEndDate());
        }
        if (request.getAlertThreshold() != null) {
            budget.setAlertThreshold(request.getAlertThreshold());
        }
    }

    private BigDecimal calculatePercentage(BigDecimal part, BigDecimal total) {
        if (total == null || total.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return part.multiply(BigDecimal.valueOf(100))
                .divide(total, 2, RoundingMode.HALF_UP);
    }
}