package com.kwanzagest.notificacao.service;

import com.kwanzagest.comum.dto.PageResponse;
import com.kwanzagest.notificacao.dto.response.NotificationResponse;
import com.kwanzagest.notificacao.entity.Notification;
import com.kwanzagest.notificacao.enums.NotificationStatus;
import com.kwanzagest.notificacao.enums.NotificationType;
import com.kwanzagest.notificacao.mapper.NotificationMapper;
import com.kwanzagest.notificacao.repository.NotificationRepository;
import com.kwanzagest.utilizador.entity.User;
import com.kwanzagest.utilizador.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final NotificationMapper notificationMapper;

    // ------------------------------------------------------------------
    // CREATE (para uso interno pelos serviços que geram alertas)
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public NotificationResponse create(User user, String title, String message, NotificationType type) {
        Notification notification = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(type)
                .status(NotificationStatus.UNREAD)
                .build();

        Notification saved = notificationRepository.save(notification);
        log.debug("Notificação criada para {}: [{}] {}", user.getEmail(), type, title);

        return notificationMapper.toResponse(saved);
    }

    // ------------------------------------------------------------------
    // LIST (paginado, filtros opcionais)
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> list(NotificationStatus status,
                                                   NotificationType type,
                                                   Pageable pageable) {
        User user = getAuthenticatedUser();

        Page<Notification> page;
        if (type != null) {
            page = notificationRepository.findAllByUserIdAndTypeOrderByCreatedAtDesc(
                    user.getId(), type, pageable);
        } else if (status != null) {
            page = notificationRepository.findAllByUserIdAndStatusOrderByCreatedAtDesc(
                    user.getId(), status, pageable);
        } else {
            page = notificationRepository.findAllByUserIdOrderByCreatedAtDesc(
                    user.getId(), pageable);
        }

        return PageResponse.from(page.map(notificationMapper::toResponse));
    }

    // ------------------------------------------------------------------
    // GET BY ID
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public NotificationResponse getById(UUID id) {
        User user = getAuthenticatedUser();
        Notification n = notificationRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Notificação não encontrada"));
        return notificationMapper.toResponse(n);
    }

    // ------------------------------------------------------------------
    // MARK AS READ
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public NotificationResponse markAsRead(UUID id) {
        User user = getAuthenticatedUser();
        Notification n = notificationRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Notificação não encontrada"));

        if (n.getStatus() == NotificationStatus.UNREAD) {
            n.setStatus(NotificationStatus.READ);
            n.setReadAt(Instant.now());
            n = notificationRepository.save(n);
        }
        return notificationMapper.toResponse(n);
    }

    // ------------------------------------------------------------------
    // MARK ALL AS READ
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public int markAllAsRead() {
        User user = getAuthenticatedUser();
        return notificationRepository.markAllAsReadByUserId(user.getId());
    }

    // ------------------------------------------------------------------
    // COUNT UNREAD
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public long countUnread() {
        User user = getAuthenticatedUser();
        return notificationRepository.countByUserIdAndStatus(user.getId(), NotificationStatus.UNREAD);
    }

    // ------------------------------------------------------------------
    // DELETE
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public void delete(UUID id) {
        User user = getAuthenticatedUser();
        Notification n = notificationRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Notificação não encontrada"));
        notificationRepository.delete(n);
    }

    // ------------------------------------------------------------------
    // Auxiliar
    // ------------------------------------------------------------------
    private User getAuthenticatedUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email;
        if (principal instanceof UserDetails userDetails) {
            email = userDetails.getUsername();
        } else if (principal instanceof String s) {
            email = s;
        } else {
            throw new IllegalStateException("Utilizador autenticado não encontrado no contexto");
        }
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Utilizador não encontrado: " + email));
    }
}