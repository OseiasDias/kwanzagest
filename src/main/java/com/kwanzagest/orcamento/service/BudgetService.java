package com.kwanzagest.orcamento.service;

import com.kwanzagest.orcamento.dto.request.CreateBudgetRequest;
import com.kwanzagest.orcamento.dto.request.UpdateBudgetRequest;
import com.kwanzagest.orcamento.dto.response.BudgetResponse;

import java.util.List;
import java.util.UUID;

public interface BudgetService {

    BudgetResponse create(CreateBudgetRequest request);

    List<BudgetResponse> listAll();

    List<BudgetResponse> listActive();

    BudgetResponse getById(UUID id);

    BudgetResponse update(UUID id, UpdateBudgetRequest request);

    void cancel(UUID id);

    /**
     * Recalcula o consumo do orçamento e gera alertas se os limiares forem atingidos.
     * Chamado após criar/atualizar/cancelar transações.
     */
    void evaluateAndGenerateAlerts(UUID budgetId);
}