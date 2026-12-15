package com.kwanzagest.meta.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateGoalRequest {

    @NotBlank(message = "O nome da meta é obrigatório")
    @Size(min = 2, max = 150, message = "O nome deve ter entre 2 e 150 caracteres")
    private String name;

    @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres")
    private String description;

    @NotNull(message = "O valor alvo é obrigatório")
    @DecimalMin(value = "0.01", message = "O valor alvo deve ser superior a zero")
    private BigDecimal targetAmount;

    @Pattern(regexp = "^[A-Z]{3}$", message = "A moeda deve ter exatamente 3 letras maiúsculas (ex.: AOA)")
    @Builder.Default
    private String currency = "AOA";

    @NotNull(message = "A data de início é obrigatória")
    private LocalDate startDate;

    private LocalDate targetDate;
}