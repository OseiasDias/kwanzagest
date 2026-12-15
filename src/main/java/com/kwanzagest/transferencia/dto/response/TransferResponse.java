package com.kwanzagest.transferencia.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.kwanzagest.transferencia.enums.TransferStatus;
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
public class TransferResponse {

    private UUID id;
    private UUID sourceAccountId;
    private String sourceAccountName;
    private UUID destinationAccountId;
    private String destinationAccountName;
    private BigDecimal amount;
    private String description;
    private Instant transferDate;
    private TransferStatus status;
    private String reference;
    private Instant createdAt;
}