package com.kwanzagest.auditoria.service;

import com.kwanzagest.auditoria.dto.response.AuditLogResponse;
import com.kwanzagest.comum.dto.PageResponse;
import com.kwanzagest.utilizador.entity.User;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.UUID;

public interface AuditLogService {

    void record(User user,
                String action,
                String entityName,
                UUID entityId,
                String oldValue,
                String newValue,
                String ipAddress);

    PageResponse<AuditLogResponse> search(UUID userId,
                                          String entityName,
                                          UUID entityId,
                                          String action,
                                          Instant startDate,
                                          Instant endDate,
                                          Pageable pageable);
}