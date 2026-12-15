package com.kwanzagest.configuracoes.dto.request;

import com.kwanzagest.utilizador.enums.Theme;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateSettingsRequest {

    @Pattern(regexp = "^[A-Z]{3}$", message = "A moeda deve ter exatamente 3 letras maiúsculas (ex.: AOA)")
    private String defaultCurrency;

    @Size(min = 2, max = 10, message = "O idioma deve ter entre 2 e 10 caracteres")
    private String language;

    @Size(max = 20, message = "O formato de data deve ter no máximo 20 caracteres")
    private String dateFormat;

    private Theme theme;

    // Preferências de notificação
    private Boolean budgetAlerts;
    private Boolean transactionAlerts;
    private Boolean goalAlerts;
    private Boolean emailEnabled;
    private Boolean pushEnabled;
}