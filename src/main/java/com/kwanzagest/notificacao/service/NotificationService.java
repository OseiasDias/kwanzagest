package com.kwanzagest.notificacao.service;

import com.kwanzagest.comum.dto.PageResponse;
import com.kwanzagest.notificacao.dto.response.NotificationResponse;
import com.kwanzagest.notificacao.enums.NotificationStatus;
import com.kwanzagest.notificacao.enums.NotificationType;
import com.kwanzagest.utilizador.entity.User;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface NotificationService {

    NotificationResponse create(User user, String title, String message, NotificationType type);

    PageResponse<NotificationResponse> list(NotificationStatus status, NotificationType type, Pageable pageable);

    NotificationResponse getById(UUID id);

    NotificationResponse markAsRead(UUID id);

    int markAllAsRead();

    long countUnread();

    void delete(UUID id);
}