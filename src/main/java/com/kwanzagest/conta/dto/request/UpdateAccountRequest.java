package com.kwanzagest.conta.dto.request;

import com.kwanzagest.conta.enums.AccountType;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateAccountRequest {

    @Size(min = 2, max = 150, message = "O nome deve ter entre 2 e 150 caracteres")
    private String name;

    private AccountType accountType;

    @Size(max = 150, message = "A instituição deve ter no máximo 150 caracteres")
    private String institution;

    @Pattern(regexp = "^[A-Z]{3}$", message = "A moeda deve ter exatamente 3 letras maiúsculas (ex.: AOA)")
    private String currency;

    @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres")
    private String description;
}