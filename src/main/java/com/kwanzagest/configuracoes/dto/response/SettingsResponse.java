package com.kwanzagest.configuracoes.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.kwanzagest.utilizador.enums.Theme;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SettingsResponse {

    private UUID userId;
    private String defaultCurrency;
    private String language;
    private String dateFormat;
    private Theme theme;

    // Preferências de notificação
    private boolean budgetAlerts;
    private boolean transactionAlerts;
    private boolean goalAlerts;
    private boolean emailEnabled;
    private boolean pushEnabled;

    private Instant createdAt;
    private Instant updatedAt;
}