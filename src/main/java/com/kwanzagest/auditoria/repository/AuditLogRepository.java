package com.kwanzagest.auditoria.repository;

import com.kwanzagest.auditoria.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    @Query("""
            SELECT a FROM AuditLog a
            WHERE (:userId IS NULL OR a.user.id = :userId)
              AND (:entityName IS NULL OR a.entityName = :entityName)
              AND (:entityId IS NULL OR a.entityId = :entityId)
              AND (:action IS NULL OR a.action = :action)
              AND (:startDate IS NULL OR a.createdAt >= :startDate)
              AND (:endDate IS NULL OR a.createdAt <= :endDate)
            ORDER BY a.createdAt DESC
            """)
    Page<AuditLog> search(@Param("userId") UUID userId,
                          @Param("entityName") String entityName,
                          @Param("entityId") UUID entityId,
                          @Param("action") String action,
                          @Param("startDate") Instant startDate,
                          @Param("endDate") Instant endDate,
                          Pageable pageable);
}