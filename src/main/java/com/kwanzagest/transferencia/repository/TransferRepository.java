package com.kwanzagest.transferencia.repository;

import com.kwanzagest.transferencia.entity.Transfer;
import com.kwanzagest.transferencia.enums.TransferStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface TransferRepository extends JpaRepository<Transfer, UUID> {

    Optional<Transfer> findByIdAndUserId(UUID id, UUID userId);

    /**
     * Lista paginada com filtros opcionais (conta, período, status).
     */
    @Query("""
            SELECT t FROM Transfer t
            WHERE t.user.id = :userId
              AND (:accountId IS NULL OR t.sourceAccount.id = :accountId OR t.destinationAccount.id = :accountId)
              AND (:status IS NULL OR t.status = :status)
              AND (:startDate IS NULL OR t.transferDate >= :startDate)
              AND (:endDate IS NULL OR t.transferDate <= :endDate)
            ORDER BY t.transferDate DESC, t.createdAt DESC
            """)
    Page<Transfer> search(@Param("userId") UUID userId,
                          @Param("accountId") UUID accountId,
                          @Param("status") TransferStatus status,
                          @Param("startDate") Instant startDate,
                          @Param("endDate") Instant endDate,
                          Pageable pageable);
}