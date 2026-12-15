package com.kwanzagest.notificacao.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.kwanzagest.notificacao.enums.NotificationStatus;
import com.kwanzagest.notificacao.enums.NotificationType;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotificationResponse {

    private UUID id;
    private String title;
    private String message;
    private NotificationType type;
    private NotificationStatus status;
    private Instant createdAt;
    private Instant readAt;
}