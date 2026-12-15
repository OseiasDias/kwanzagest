package com.kwanzagest.conta.dto.request;

import com.kwanzagest.conta.enums.AccountType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateAccountRequest {

    @NotBlank(message = "O nome da conta é obrigatório")
    @Size(min = 2, max = 150, message = "O nome deve ter entre 2 e 150 caracteres")
    private String name;

    @NotNull(message = "O tipo de conta é obrigatório")
    private AccountType accountType;

    @Size(max = 150, message = "A instituição deve ter no máximo 150 caracteres")
    private String institution;

    @NotNull(message = "O saldo inicial é obrigatório")
    @DecimalMin(value = "0.0", inclusive = true, message = "O saldo inicial não pode ser negativo")
    private BigDecimal initialBalance;

    @Pattern(regexp = "^[A-Z]{3}$", message = "A moeda deve ter exatamente 3 letras maiúsculas (ex.: AOA)")
    @Builder.Default
    private String currency = "AOA";

    @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres")
    private String description;
}