package com.kwanzagest.orcamento.repository;

import com.kwanzagest.orcamento.entity.Budget;
import com.kwanzagest.orcamento.enums.BudgetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BudgetRepository extends JpaRepository<Budget, UUID> {

    List<Budget> findAllByUserIdOrderByStartDateDesc(UUID userId);

    List<Budget> findAllByUserIdAndStatus(UUID userId, BudgetStatus status);

    Optional<Budget> findByIdAndUserId(UUID id, UUID userId);

    @Query("""
            SELECT b FROM Budget b
            WHERE b.user.id = :userId
              AND b.status = 'ACTIVE'
              AND CURRENT_DATE BETWEEN b.startDate AND b.endDate
            """)
    List<Budget> findActiveForToday(@Param("userId") UUID userId);

    boolean existsByNameAndUserIdAndStatus(String name, UUID userId, BudgetStatus status);
}