package com.kwanzagest.conta.service;

import com.kwanzagest.conta.dto.request.CreateAccountRequest;
import com.kwanzagest.conta.dto.request.UpdateAccountRequest;
import com.kwanzagest.conta.dto.response.AccountResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface FinancialAccountService {

    AccountResponse create(CreateAccountRequest request);

    List<AccountResponse> listAll();

    AccountResponse getById(UUID id);

    AccountResponse update(UUID id, UpdateAccountRequest request);

    void deactivate(UUID id);

    BigDecimal getConsolidatedBalance();
}