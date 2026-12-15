package com.kwanzagest.auditoria.service;

import com.kwanzagest.auditoria.dto.response.AuditLogResponse;
import com.kwanzagest.auditoria.entity.AuditLog;
import com.kwanzagest.auditoria.repository.AuditLogRepository;
import com.kwanzagest.comum.dto.PageResponse;
import com.kwanzagest.utilizador.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(User user,
                       String action,
                       String entityName,
                       UUID entityId,
                       String oldValue,
                       String newValue,
                       String ipAddress) {

        AuditLog logEntry = AuditLog.builder()
                .user(user)
                .action(action)
                .entityName(entityName)
                .entityId(entityId)
                .oldValue(oldValue)
                .newValue(newValue)
                .ipAddress(ipAddress)
                .build();

        auditLogRepository.save(logEntry);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AuditLogResponse> search(UUID userId,
                                                 String entityName,
                                                 UUID entityId,
                                                 String action,
                                                 Instant startDate,
                                                 Instant endDate,
                                                 Pageable pageable) {

        Page<AuditLog> page = auditLogRepository.search(
                userId, entityName, entityId, action, startDate, endDate, pageable);

        return PageResponse.from(page.map(this::toResponse));
    }

    private AuditLogResponse toResponse(AuditLog a) {
        return AuditLogResponse.builder()
                .id(a.getId())
                .userId(a.getUser() != null ? a.getUser().getId() : null)
                .userEmail(a.getUser() != null ? a.getUser().getEmail() : null)
                .action(a.getAction())
                .entityName(a.getEntityName())
                .entityId(a.getEntityId())
                .oldValue(a.getOldValue())
                .newValue(a.getNewValue())
                .ipAddress(a.getIpAddress())
                .createdAt(a.getCreatedAt())
                .build();
    }
}