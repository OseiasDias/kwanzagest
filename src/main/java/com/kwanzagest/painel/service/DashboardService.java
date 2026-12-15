package com.kwanzagest.painel.service;

import com.kwanzagest.painel.dto.response.DashboardResponse;

import java.time.LocalDate;

public interface DashboardService {

    /**
     * Devolve os indicadores e dados dos gráficos para o período indicado.
     * Se startDate/endDate forem null, usa o mês atual.
     */
    DashboardResponse getDashboard(LocalDate startDate, LocalDate endDate);
}