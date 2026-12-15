package com.kwanzagest.orcamento.dto.request;

import com.kwanzagest.orcamento.enums.BudgetPeriod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateBudgetRequest {

    @NotBlank(message = "O nome do orçamento é obrigatório")
    @Size(min = 2, max = 150, message = "O nome deve ter entre 2 e 150 caracteres")
    private String name;

    @NotNull(message = "O limite do orçamento é obrigatório")
    @DecimalMin(value = "0.01", message = "O limite deve ser superior a zero")
    private BigDecimal amountLimit;

    @NotNull(message = "O período é obrigatório")
    private BudgetPeriod period;

    @NotNull(message = "A data de início é obrigatória")
    private LocalDate startDate;

    @NotNull(message = "A data de fim é obrigatória")
    private LocalDate endDate;

    @DecimalMin(value = "1.00", message = "O limiar de alerta deve estar entre 1 e 200")
    @DecimalMax(value = "200.00", message = "O limiar de alerta deve estar entre 1 e 200")
    @Builder.Default
    private BigDecimal alertThreshold = new BigDecimal("80.00");

    /**
     * Lista de categorias associadas ao orçamento.
     * Pode ser vazia (orçamento global) ou conter várias.
     */
    @Valid
    private List<CategoryAllocation> categories;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CategoryAllocation {

        @NotNull(message = "O ID da categoria é obrigatório")
        private UUID categoryId;

        @NotNull(message = "O valor alocado é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor alocado deve ser superior a zero")
        private BigDecimal allocatedAmount;
    }
}