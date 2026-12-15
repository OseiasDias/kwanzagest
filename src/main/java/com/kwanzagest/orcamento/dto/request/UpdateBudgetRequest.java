package com.kwanzagest.orcamento.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateBudgetRequest {

    @Size(min = 2, max = 150, message = "O nome deve ter entre 2 e 150 caracteres")
    private String name;

    @DecimalMin(value = "0.01", message = "O limite deve ser superior a zero")
    private BigDecimal amountLimit;

    private LocalDate startDate;

    private LocalDate endDate;

    @DecimalMin(value = "1.00", message = "O limiar de alerta deve estar entre 1 e 200")
    @DecimalMax(value = "200.00", message = "O limiar de alerta deve estar entre 1 e 200")
    private BigDecimal alertThreshold;

    @Valid
    private List<CreateBudgetRequest.CategoryAllocation> categories;
}