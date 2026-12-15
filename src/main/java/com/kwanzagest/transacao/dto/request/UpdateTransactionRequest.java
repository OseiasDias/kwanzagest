package com.kwanzagest.transacao.dto.request;

import com.kwanzagest.transacao.enums.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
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
public class UpdateTransactionRequest {

    private UUID categoryId;

    @DecimalMin(value = "0.01", message = "O valor deve ser superior a zero")
    private BigDecimal amount;

    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
    private String description;

    private LocalDate transactionDate;

    private PaymentMethod paymentMethod;

    @Size(max = 100, message = "A referência deve ter no máximo 100 caracteres")
    private String reference;

    @Size(max = 2000, message = "As notas devem ter no máximo 2000 caracteres")
    private String notes;
}