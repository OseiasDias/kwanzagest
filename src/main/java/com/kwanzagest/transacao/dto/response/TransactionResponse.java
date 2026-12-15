package com.kwanzagest.transacao.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.kwanzagest.transacao.enums.PaymentMethod;
import com.kwanzagest.transacao.enums.TransactionStatus;
import com.kwanzagest.transacao.enums.TransactionType;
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
public class TransactionResponse {

    private UUID id;
    private UUID accountId;
    private String accountName;
    private UUID categoryId;
    private String categoryName;
    private TransactionType type;
    private BigDecimal amount;
    private String description;
    private LocalDate transactionDate;
    private PaymentMethod paymentMethod;
    private TransactionStatus status;
    private String reference;
    private String notes;
    private Instant createdAt;
    private Instant updatedAt;
}