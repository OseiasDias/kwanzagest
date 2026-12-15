package com.kwanzagest.transacao.repository;

import com.kwanzagest.transacao.entity.Transaction;
import com.kwanzagest.transacao.enums.TransactionStatus;
import com.kwanzagest.transacao.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    Optional<Transaction> findByIdAndUserId(UUID id, UUID userId);

    /**
     * Lista paginada com filtros opcionais (período, conta, categoria, tipo, status).
     */
    @Query("""
            SELECT t FROM Transaction t
            WHERE t.user.id = :userId
              AND (:accountId IS NULL OR t.account.id = :accountId)
              AND (:categoryId IS NULL OR t.category.id = :categoryId)
              AND (:type IS NULL OR t.type = :type)
              AND (:status IS NULL OR t.status = :status)
              AND (:startDate IS NULL OR t.transactionDate >= :startDate)
              AND (:endDate IS NULL OR t.transactionDate <= :endDate)
            ORDER BY t.transactionDate DESC, t.createdAt DESC
            """)
    Page<Transaction> search(@Param("userId") UUID userId,
                             @Param("accountId") UUID accountId,
                             @Param("categoryId") UUID categoryId,
                             @Param("type") TransactionType type,
                             @Param("status") TransactionStatus status,
                             @Param("startDate") LocalDate startDate,
                             @Param("endDate") LocalDate endDate,
                             Pageable pageable);

    /**
     * Total de receitas ou despesas num período, excluindo canceladas.
     */
    @Query("""
            SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t
            WHERE t.user.id = :userId
              AND t.type = :type
              AND t.status <> com.kwanzagest.transacao.enums.TransactionStatus.CANCELLED
              AND (:startDate IS NULL OR t.transactionDate >= :startDate)
              AND (:endDate IS NULL OR t.transactionDate <= :endDate)
            """)
    BigDecimal sumByTypeAndPeriod(@Param("userId") UUID userId,
                                  @Param("type") TransactionType type,
                                  @Param("startDate") LocalDate startDate,
                                  @Param("endDate") LocalDate endDate);

    /**
     * Total gasto numa categoria num período (para orçamentos), excluindo canceladas.
     */
    @Query("""
            SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t
            WHERE t.user.id = :userId
              AND t.category.id = :categoryId
              AND t.type = com.kwanzagest.transacao.enums.TransactionType.EXPENSE
              AND t.status <> com.kwanzagest.transacao.enums.TransactionStatus.CANCELLED
              AND (:startDate IS NULL OR t.transactionDate >= :startDate)
              AND (:endDate IS NULL OR t.transactionDate <= :endDate)
            """)
    BigDecimal sumExpensesByCategoryAndPeriod(@Param("userId") UUID userId,
                                              @Param("categoryId") UUID categoryId,
                                              @Param("startDate") LocalDate startDate,
                                              @Param("endDate") LocalDate endDate);

    /**
     * Verifica se uma categoria está em uso (para impedir eliminação física).
     */
    boolean existsByCategoryId(UUID categoryId);

        @Query("""
            SELECT COUNT(t) FROM Transaction t
            WHERE t.user.id = :userId
              AND t.status <> com.kwanzagest.transacao.enums.TransactionStatus.CANCELLED
              AND (:startDate IS NULL OR t.transactionDate >= :startDate)
              AND (:endDate IS NULL OR t.transactionDate <= :endDate)
            """)
    long countNonCancelledByPeriod(@Param("userId") UUID userId,
                                   @Param("startDate") LocalDate startDate,
                                   @Param("endDate") LocalDate endDate);
}