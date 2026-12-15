package com.kwanzagest.transferencia.mapper;

import com.kwanzagest.conta.entity.FinancialAccount;
import com.kwanzagest.transferencia.dto.request.CreateTransferRequest;
import com.kwanzagest.transferencia.dto.response.TransferResponse;
import com.kwanzagest.transferencia.entity.Transfer;
import com.kwanzagest.transferencia.enums.TransferStatus;
import com.kwanzagest.utilizador.entity.User;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class TransferMapper {

    public Transfer toEntity(CreateTransferRequest request,
                             User user,
                             FinancialAccount source,
                             FinancialAccount destination) {
        return Transfer.builder()
                .user(user)
                .sourceAccount(source)
                .destinationAccount(destination)
                .amount(request.getAmount())
                .description(request.getDescription())
                .transferDate(Instant.now())
                .status(TransferStatus.COMPLETED)
                .reference(request.getReference())
                .build();
    }

    public TransferResponse toResponse(Transfer transfer) {
        return TransferResponse.builder()
                .id(transfer.getId())
                .sourceAccountId(transfer.getSourceAccount().getId())
                .sourceAccountName(transfer.getSourceAccount().getName())
                .destinationAccountId(transfer.getDestinationAccount().getId())
                .destinationAccountName(transfer.getDestinationAccount().getName())
                .amount(transfer.getAmount())
                .description(transfer.getDescription())
                .transferDate(transfer.getTransferDate())
                .status(transfer.getStatus())
                .reference(transfer.getReference())
                .createdAt(transfer.getCreatedAt())
                .build();
    }
}