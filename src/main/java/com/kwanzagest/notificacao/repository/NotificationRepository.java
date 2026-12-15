package com.kwanzagest.notificacao.repository;

import com.kwanzagest.notificacao.entity.Notification;
import com.kwanzagest.notificacao.enums.NotificationStatus;
import com.kwanzagest.notificacao.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    Optional<Notification> findByIdAndUserId(UUID id, UUID userId);

    Page<Notification> findAllByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    Page<Notification> findAllByUserIdAndStatusOrderByCreatedAtDesc(
            UUID userId, NotificationStatus status, Pageable pageable);

    Page<Notification> findAllByUserIdAndTypeOrderByCreatedAtDesc(
            UUID userId, NotificationType type, Pageable pageable);

    long countByUserIdAndStatus(UUID userId, NotificationStatus status);

    @Modifying
    @Query("UPDATE Notification n SET n.status = 'READ', n.readAt = CURRENT_TIMESTAMP " +
           "WHERE n.user.id = :userId AND n.status = 'UNREAD'")
    int markAllAsReadByUserId(@Param("userId") UUID userId);
}