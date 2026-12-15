package com.kwanzagest.transacao.service;

import com.kwanzagest.comum.dto.PageResponse;
import com.kwanzagest.transacao.dto.request.CreateTransactionRequest;
import com.kwanzagest.transacao.dto.request.UpdateTransactionRequest;
import com.kwanzagest.transacao.dto.response.TransactionResponse;
import com.kwanzagest.transacao.enums.TransactionStatus;
import com.kwanzagest.transacao.enums.TransactionType;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.UUID;

public interface TransactionService {

    TransactionResponse create(CreateTransactionRequest request);

    PageResponse<TransactionResponse> list(UUID accountId,
                                           UUID categoryId,
                                           TransactionType type,
                                           TransactionStatus status,
                                           LocalDate startDate,
                                           LocalDate endDate,
                                           Pageable pageable);

    TransactionResponse getById(UUID id);

    TransactionResponse update(UUID id, UpdateTransactionRequest request);

    void cancel(UUID id);
}