package com.kwanzagest.auditoria.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuditLogResponse {

    private UUID id;
    private UUID userId;
    private String userEmail;
    private String action;
    private String entityName;
    private UUID entityId;
    private String oldValue;
    private String newValue;
    private String ipAddress;
    private Instant createdAt;
}