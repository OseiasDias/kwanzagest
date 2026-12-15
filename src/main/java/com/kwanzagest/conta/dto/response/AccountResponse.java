package com.kwanzagest.conta.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.kwanzagest.conta.enums.AccountType;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AccountResponse {

    private UUID id;
    private String name;
    private AccountType accountType;
    private String institution;
    private BigDecimal initialBalance;
    private BigDecimal currentBalance;
    private String currency;
    private String description;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;
}