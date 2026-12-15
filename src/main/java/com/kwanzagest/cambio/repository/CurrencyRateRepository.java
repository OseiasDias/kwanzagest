package com.kwanzagest.cambio.repository;

import com.kwanzagest.cambio.entity.CurrencyRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CurrencyRateRepository extends JpaRepository<CurrencyRate, UUID> {

    /**
     * Taxa mais recente para um par de moedas, até à data indicada.
     */
    @Query("""
            SELECT r FROM CurrencyRate r
            WHERE r.baseCurrency = :base
              AND r.targetCurrency = :target
              AND r.effectiveDate <= :date
            ORDER BY r.effectiveDate DESC
            """)
    List<CurrencyRate> findLatestForPair(@Param("base") String base,
                                         @Param("target") String target,
                                         @Param("date") LocalDate date,
                                         org.springframework.data.domain.Pageable pageable);

    Optional<CurrencyRate> findByBaseCurrencyAndTargetCurrencyAndEffectiveDate(
            String baseCurrency, String targetCurrency, LocalDate effectiveDate);

    List<CurrencyRate> findAllByBaseCurrencyAndTargetCurrencyOrderByEffectiveDateDesc(
            String baseCurrency, String targetCurrency);
}