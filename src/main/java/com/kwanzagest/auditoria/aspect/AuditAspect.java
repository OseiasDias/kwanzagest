package com.kwanzagest.auditoria.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kwanzagest.auditoria.annotation.Auditable;
import com.kwanzagest.auditoria.service.AuditLogService;
import com.kwanzagest.utilizador.entity.User;
import com.kwanzagest.utilizador.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.UUID;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogService auditLogService;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @AfterReturning(pointcut = "@annotation(auditable)", returning = "result")
    public void auditAfterReturning(JoinPoint joinPoint, Auditable auditable, Object result) {
        try {
            User user = getAuthenticatedUser();
            String ipAddress = getClientIpAddress();

            UUID entityId = extractEntityId(result);
            String newValue = serializeSafely(result);

            auditLogService.record(
                    user,
                    auditable.action(),
                    auditable.entityName(),
                    entityId,
                    null,          // oldValue não disponível no @AfterReturning
                    newValue,
                    ipAddress
            );

            log.debug("Auditoria: {} em {} (id={})", auditable.action(), auditable.entityName(), entityId);
        } catch (Exception ex) {
            // Nunca falhar a operação principal por causa da auditoria
            log.warn("Falha ao registar auditoria: {}", ex.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------
    private User getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }
        Object principal = auth.getPrincipal();
        String email = (principal instanceof org.springframework.security.core.userdetails.UserDetails ud)
                ? ud.getUsername()
                : principal.toString();
        return userRepository.findByEmail(email).orElse(null);
    }

    private String getClientIpAddress() {
        try {
            ServletRequestAttributes attrs =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) {
                return null;
            }
            HttpServletRequest request = attrs.getRequest();
            String xff = request.getHeader("X-Forwarded-For");
            if (xff != null && !xff.isEmpty()) {
                return xff.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        } catch (Exception ex) {
            return null;
        }
    }

    private UUID extractEntityId(Object result) {
        if (result == null) {
            return null;
        }
        try {
            Method getId = result.getClass().getMethod("getId");
            Object id = getId.invoke(result);
            if (id instanceof UUID uuid) {
                return uuid;
            }
        } catch (Exception ignored) {
            // O resultado pode não ter getId() — é ok
        }
        return null;
    }

    private String serializeSafely(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception ex) {
            return null;
        }
    }
}