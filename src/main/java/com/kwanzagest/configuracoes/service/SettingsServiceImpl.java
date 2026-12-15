package com.kwanzagest.configuracoes.service;

import com.kwanzagest.configuracoes.dto.request.UpdateSettingsRequest;
import com.kwanzagest.configuracoes.dto.response.SettingsResponse;
import com.kwanzagest.utilizador.entity.NotificationPreference;
import com.kwanzagest.utilizador.entity.User;
import com.kwanzagest.utilizador.entity.UserSetting;
import com.kwanzagest.utilizador.repository.NotificationPreferenceRepository;
import com.kwanzagest.utilizador.repository.UserRepository;
import com.kwanzagest.utilizador.repository.UserSettingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SettingsServiceImpl implements SettingsService {

    private final UserRepository userRepository;
    private final UserSettingRepository userSettingRepository;
    private final NotificationPreferenceRepository notificationPreferenceRepository;

    // ------------------------------------------------------------------
    // GET
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public SettingsResponse getCurrentSettings() {
        User user = getAuthenticatedUser();

        UserSetting setting = userSettingRepository.findByUserId(user.getId())
                .orElseGet(() -> createDefaultSetting(user));

        NotificationPreference prefs = notificationPreferenceRepository.findByUserId(user.getId())
                .orElseGet(() -> createDefaultPreferences(user));

        return toResponse(user.getId(), setting, prefs);
    }

    // ------------------------------------------------------------------
    // UPDATE
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public SettingsResponse updateSettings(UpdateSettingsRequest request) {
        User user = getAuthenticatedUser();

        UserSetting setting = userSettingRepository.findByUserId(user.getId())
                .orElseGet(() -> createDefaultSetting(user));

        NotificationPreference prefs = notificationPreferenceRepository.findByUserId(user.getId())
                .orElseGet(() -> createDefaultPreferences(user));

        // Aplicar alterações de UserSetting
        if (request.getDefaultCurrency() != null) {
            setting.setDefaultCurrency(request.getDefaultCurrency());
        }
        if (request.getLanguage() != null) {
            setting.setLanguage(request.getLanguage());
        }
        if (request.getDateFormat() != null) {
            setting.setDateFormat(request.getDateFormat());
        }
        if (request.getTheme() != null) {
            setting.setTheme(request.getTheme());
        }

        // Aplicar alterações de NotificationPreference
        if (request.getBudgetAlerts() != null) {
            prefs.setBudgetAlerts(request.getBudgetAlerts());
        }
        if (request.getTransactionAlerts() != null) {
            prefs.setTransactionAlerts(request.getTransactionAlerts());
        }
        if (request.getGoalAlerts() != null) {
            prefs.setGoalAlerts(request.getGoalAlerts());
        }
        if (request.getEmailEnabled() != null) {
            prefs.setEmailEnabled(request.getEmailEnabled());
        }
        if (request.getPushEnabled() != null) {
            prefs.setPushEnabled(request.getPushEnabled());
        }

        userSettingRepository.save(setting);
        notificationPreferenceRepository.save(prefs);

        log.info("Configurações atualizadas para {}", user.getEmail());
        return toResponse(user.getId(), setting, prefs);
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------
    private UserSetting createDefaultSetting(User user) {
        return userSettingRepository.save(UserSetting.builder().user(user).build());
    }

    private NotificationPreference createDefaultPreferences(User user) {
        return notificationPreferenceRepository.save(NotificationPreference.builder().user(user).build());
    }

    private SettingsResponse toResponse(java.util.UUID userId,
                                        UserSetting s,
                                        NotificationPreference p) {
        return SettingsResponse.builder()
                .userId(userId)
                .defaultCurrency(s.getDefaultCurrency())
                .language(s.getLanguage())
                .dateFormat(s.getDateFormat())
                .theme(s.getTheme())
                .budgetAlerts(p.isBudgetAlerts())
                .transactionAlerts(p.isTransactionAlerts())
                .goalAlerts(p.isGoalAlerts())
                .emailEnabled(p.isEmailEnabled())
                .pushEnabled(p.isPushEnabled())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }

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