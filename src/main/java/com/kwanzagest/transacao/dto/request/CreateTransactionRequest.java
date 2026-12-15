package com.kwanzagest.transacao.dto.request;

import com.kwanzagest.transacao.enums.PaymentMethod;
import com.kwanzagest.transacao.enums.TransactionType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateTransactionRequest {

    @NotNull(message = "A conta é obrigatória")
    private UUID accountId;

    @NotNull(message = "A categoria é obrigatória")
    private UUID categoryId;

    @NotNull(message = "O tipo é obrigatório (INCOME ou EXPENSE)")
    private TransactionType type;

    @NotNull(message = "O valor é obrigatório")
    @DecimalMin(value = "0.01", message = "O valor deve ser superior a zero")
    private BigDecimal amount;

    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
    private String description;

    @NotNull(message = "A data da transação é obrigatória")
    private LocalDate transactionDate;

    @Builder.Default
    private PaymentMethod paymentMethod = PaymentMethod.CASH;

    @Size(max = 100, message = "A referência deve ter no máximo 100 caracteres")
    private String reference;

    @Size(max = 2000, message = "As notas devem ter no máximo 2000 caracteres")
    private String notes;
}