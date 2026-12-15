package com.kwanzagest.orcamento.repository;

import com.kwanzagest.orcamento.entity.BudgetAlert;
import com.kwanzagest.orcamento.enums.AlertStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface BudgetAlertRepository extends JpaRepository<BudgetAlert, UUID> {

    List<BudgetAlert> findAllByBudgetIdOrderByTriggeredAtDesc(UUID budgetId);

    List<BudgetAlert> findAllByUserIdAndStatus(UUID userId, AlertStatus status);

    /**
     * Verifica se já existe alerta para o mesmo orçamento e percentagem (evitar duplicados — RN05).
     */
    @Query("""
            SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END
            FROM BudgetAlert a
            WHERE a.budget.id = :budgetId
              AND a.thresholdPercentage = :threshold
            """)
    boolean existsByBudgetIdAndThreshold(@Param("budgetId") UUID budgetId,
                                         @Param("threshold") BigDecimal threshold);
}