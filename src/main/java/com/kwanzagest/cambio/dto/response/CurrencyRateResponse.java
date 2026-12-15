package com.kwanzagest.cambio.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CurrencyRateResponse {

    private UUID id;
    private String baseCurrency;
    private String targetCurrency;
    private BigDecimal exchangeRate;
    private LocalDate effectiveDate;
    private String source;
    private Instant createdAt;
}