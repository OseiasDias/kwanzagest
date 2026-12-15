package com.kwanzagest.conta.repository;

import com.kwanzagest.conta.entity.FinancialAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FinancialAccountRepository extends JpaRepository<FinancialAccount, UUID> {

    List<FinancialAccount> findAllByUserIdAndActiveTrue(UUID userId);

    List<FinancialAccount> findAllByUserId(UUID userId);

    Optional<FinancialAccount> findByIdAndUserId(UUID id, UUID userId);

    /**
     * Bloqueio pessimista para operações financeiras (atualização de saldo).
     * Usado em TransactionService e TransferService para evitar condições de corrida.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM FinancialAccount a WHERE a.id = :id AND a.user.id = :userId")
    Optional<FinancialAccount> findByIdAndUserIdForUpdate(@Param("id") UUID id,
                                                          @Param("userId") UUID userId);

    boolean existsByNameAndUserId(String name, UUID userId);
}