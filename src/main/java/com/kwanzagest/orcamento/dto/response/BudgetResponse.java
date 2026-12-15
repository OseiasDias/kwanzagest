package com.kwanzagest.orcamento.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.kwanzagest.orcamento.enums.BudgetPeriod;
import com.kwanzagest.orcamento.enums.BudgetStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BudgetResponse {

    private UUID id;
    private String name;
    private BigDecimal amountLimit;
    private BudgetPeriod period;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal alertThreshold;
    private BudgetStatus status;

    // Campos calculados (RN05)
    private BigDecimal totalSpent;
    private BigDecimal remainingAmount;
    private BigDecimal consumptionPercentage;

    private List<CategoryAllocationResponse> categories;
    private Instant createdAt;
    private Instant updatedAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CategoryAllocationResponse {
        private UUID categoryId;
        private String categoryName;
        private BigDecimal allocatedAmount;
        private BigDecimal spentAmount;
        private BigDecimal consumptionPercentage;
    }
}