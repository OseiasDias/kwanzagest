package com.kwanzagest.orcamento.repository;

import com.kwanzagest.orcamento.entity.BudgetCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BudgetCategoryRepository extends JpaRepository<BudgetCategory, UUID> {

    List<BudgetCategory> findAllByBudgetId(UUID budgetId);

    Optional<BudgetCategory> findByBudgetIdAndCategoryId(UUID budgetId, UUID categoryId);

    boolean existsByCategoryId(UUID categoryId);
}