package com.kwanzagest.meta.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateContributionRequest {

    @NotNull(message = "A conta de origem é obrigatória")
    private UUID accountId;

    @NotNull(message = "O valor da contribuição é obrigatório")
    @DecimalMin(value = "0.01", message = "O valor deve ser superior a zero")
    private BigDecimal amount;

    @NotNull(message = "A data da contribuição é obrigatória")
    private LocalDate contributionDate;

    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
    private String description;
}