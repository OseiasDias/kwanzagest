package com.kwanzagest.cambio.service;

import com.kwanzagest.cambio.dto.response.CurrencyRateResponse;
import com.kwanzagest.cambio.entity.CurrencyRate;
import com.kwanzagest.cambio.repository.CurrencyRateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CurrencyRateServiceImpl implements CurrencyRateService {

    private final CurrencyRateRepository currencyRateRepository;

    // ------------------------------------------------------------------
    // GET LATEST
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public CurrencyRateResponse getLatestRate(String base, String target, LocalDate date) {
        String b = normalize(base);
        String t = normalize(target);
        LocalDate effective = (date != null) ? date : LocalDate.now();

        if (b.equals(t)) {
            return CurrencyRateResponse.builder()
                    .baseCurrency(b)
                    .targetCurrency(t)
                    .exchangeRate(BigDecimal.ONE)
                    .effectiveDate(effective)
                    .source("IDENTITY")
                    .build();
        }

        List<CurrencyRate> list = currencyRateRepository.findLatestForPair(b, t, effective, PageRequest.of(0, 1));
        if (list.isEmpty()) {
            throw new IllegalArgumentException("Taxa de câmbio não encontrada para " + b + " → " + t);
        }

        return toResponse(list.get(0));
    }

    // ------------------------------------------------------------------
    // GET HISTORY
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public List<CurrencyRateResponse> getHistory(String base, String target) {
        String b = normalize(base);
        String t = normalize(target);
        return currencyRateRepository
                .findAllByBaseCurrencyAndTargetCurrencyOrderByEffectiveDateDesc(b, t)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ------------------------------------------------------------------
    // CONVERT
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public BigDecimal convert(String base, String target, BigDecimal amount, LocalDate date) {
        String b = normalize(base);
        String t = normalize(target);

        if (b.equals(t)) {
            return amount;
        }

        CurrencyRate rate = currencyRateRepository
                .findLatestForPair(b, t, date != null ? date : LocalDate.now(), PageRequest.of(0, 1))
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Taxa de câmbio não encontrada para " + b + " → " + t));

        return amount.multiply(rate.getExchangeRate()).setScale(4, RoundingMode.HALF_UP);
    }

    // ------------------------------------------------------------------
    // CREATE
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public CurrencyRateResponse create(String base, String target, BigDecimal rate,
                                       LocalDate effectiveDate, String source) {
        String b = normalize(base);
        String t = normalize(target);

        if (b.equals(t)) {
            throw new IllegalArgumentException("As moedas de origem e destino devem ser diferentes");
        }
        if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("A taxa de câmbio deve ser superior a zero");
        }

        LocalDate effective = (effectiveDate != null) ? effectiveDate : LocalDate.now();

        // Se já existir para o mesmo par e data, atualizar
        CurrencyRate entity = currencyRateRepository
                .findByBaseCurrencyAndTargetCurrencyAndEffectiveDate(b, t, effective)
                .orElseGet(() -> CurrencyRate.builder()
                        .baseCurrency(b)
                        .targetCurrency(t)
                        .effectiveDate(effective)
                        .build());

        entity.setExchangeRate(rate);
        entity.setSource(source);

        CurrencyRate saved = currencyRateRepository.save(entity);
        log.info("Taxa de câmbio {} → {} = {} (data {})", b, t, rate, effective);

        return toResponse(saved);
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------
    private String normalize(String currency) {
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("A moeda é obrigatória");
        }
        String c = currency.trim().toUpperCase();
        if (c.length() != 3) {
            throw new IllegalArgumentException("A moeda deve ter exatamente 3 letras (ex.: AOA, USD)");
        }
        return c;
    }

    private CurrencyRateResponse toResponse(CurrencyRate r) {
        return CurrencyRateResponse.builder()
                .id(r.getId())
                .baseCurrency(r.getBaseCurrency())
                .targetCurrency(r.getTargetCurrency())
                .exchangeRate(r.getExchangeRate())
                .effectiveDate(r.getEffectiveDate())
                .source(r.getSource())
                .createdAt(r.getCreatedAt())
                .build();
    }
}