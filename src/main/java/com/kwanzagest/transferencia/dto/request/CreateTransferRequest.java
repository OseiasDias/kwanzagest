package com.kwanzagest.transferencia.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateTransferRequest {

    @NotNull(message = "A conta de origem é obrigatória")
    private UUID sourceAccountId;

    @NotNull(message = "A conta de destino é obrigatória")
    private UUID destinationAccountId;

    @NotNull(message = "O valor é obrigatório")
    @DecimalMin(value = "0.01", message = "O valor deve ser superior a zero")
    private BigDecimal amount;

    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
    private String description;

    @Size(max = 100, message = "A referência deve ter no máximo 100 caracteres")
    private String reference;
}