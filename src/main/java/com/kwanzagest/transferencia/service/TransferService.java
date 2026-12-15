package com.kwanzagest.transferencia.service;

import com.kwanzagest.comum.dto.PageResponse;
import com.kwanzagest.transferencia.dto.request.CreateTransferRequest;
import com.kwanzagest.transferencia.dto.response.TransferResponse;
import com.kwanzagest.transferencia.enums.TransferStatus;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.UUID;

public interface TransferService {

    TransferResponse create(CreateTransferRequest request);

    PageResponse<TransferResponse> list(UUID accountId,
                                        TransferStatus status,
                                        Instant startDate,
                                        Instant endDate,
                                        Pageable pageable);

    TransferResponse getById(UUID id);

    void cancel(UUID id);
}