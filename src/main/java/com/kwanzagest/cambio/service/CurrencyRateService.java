package com.kwanzagest.cambio.service;

import com.kwanzagest.cambio.dto.response.CurrencyRateResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface CurrencyRateService {

    CurrencyRateResponse getLatestRate(String base, String target, LocalDate date);

    List<CurrencyRateResponse> getHistory(String base, String target);

    BigDecimal convert(String base, String target, BigDecimal amount, LocalDate date);

    CurrencyRateResponse create(String base, String target, BigDecimal rate, LocalDate effectiveDate, String source);
}