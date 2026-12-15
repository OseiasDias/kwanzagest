package com.kwanzagest.autenticacao.service;

import com.kwanzagest.autenticacao.dto.request.LoginRequest;
import com.kwanzagest.autenticacao.dto.request.RefreshTokenRequest;
import com.kwanzagest.autenticacao.dto.request.RegisterRequest;
import com.kwanzagest.autenticacao.dto.response.AuthResponse;
import com.kwanzagest.autenticacao.entity.PasswordResetToken;
import com.kwanzagest.autenticacao.entity.RefreshToken;
import com.kwanzagest.autenticacao.mapper.AuthMapper;
import com.kwanzagest.autenticacao.repository.PasswordResetTokenRepository;
import com.kwanzagest.autenticacao.repository.RefreshTokenRepository;
import com.kwanzagest.seguranca.JwtService;
import com.kwanzagest.utilizador.entity.NotificationPreference;
import com.kwanzagest.utilizador.entity.Role;
import com.kwanzagest.utilizador.entity.User;
import com.kwanzagest.utilizador.entity.UserSetting;
import com.kwanzagest.utilizador.enums.UserStatus;
import com.kwanzagest.utilizador.repository.NotificationPreferenceRepository;
import com.kwanzagest.utilizador.repository.RoleRepository;
import com.kwanzagest.utilizador.repository.UserRepository;
import com.kwanzagest.utilizador.repository.UserSettingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final UserSettingRepository userSettingRepository;
    private final NotificationPreferenceRepository notificationPreferenceRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AuthMapper authMapper;

    @Value("${app.jwt.access-token-expiration-ms}")
    private long accessTokenExpirationMs;

    @Value("${app.jwt.refresh-token-expiration-ms}")
    private long refreshTokenExpirationMs;

    @Value("${app.password-reset.token-expiration-ms:3600000}")
    private long passwordResetTokenExpirationMs;

    // ------------------------------------------------------------------
    // REGISTER
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Já existe um utilizador com este email");
        }

        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new IllegalStateException("Papel USER não encontrado. Verifique a migração V1."));

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .status(UserStatus.ACTIVE)
                .build();
        user.getRoles().add(userRole);

        user = userRepository.save(user);

        // Criar configurações padrão e preferências de notificação
        userSettingRepository.save(UserSetting.builder().user(user).build());
        notificationPreferenceRepository.save(NotificationPreference.builder().user(user).build());

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = createAndPersistRefreshToken(user);

        return authMapper.toAuthResponse(user, accessToken, refreshToken, accessTokenExpirationMs / 1000);
    }

    // ------------------------------------------------------------------
    // LOGIN
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            if (!authentication.isAuthenticated()) {
                throw new IllegalArgumentException("Credenciais inválidas");
            }
        } catch (AuthenticationException ex) {
            throw new IllegalArgumentException("Credenciais inválidas");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Credenciais inválidas"));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new IllegalStateException("Conta não está ativa");
        }

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = createAndPersistRefreshToken(user);

        return authMapper.toAuthResponse(user, accessToken, refreshToken, accessTokenExpirationMs / 1000);
    }

    // ------------------------------------------------------------------
    // REFRESH
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        String rawToken = request.getRefreshToken();

        if (!jwtService.isRefreshToken(rawToken)) {
            throw new IllegalArgumentException("Token fornecido não é um refresh token válido");
        }

        String tokenHash = hashToken(rawToken);

        RefreshToken stored = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Refresh token inválido"));

        if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Refresh token expirado ou revogado");
        }

        User user = stored.getUser();

        // Rotação: revogar o token antigo e emitir um novo
        stored.setRevoked(true);
        refreshTokenRepository.save(stored);

        String newAccessToken = jwtService.generateAccessToken(user);
        String newRefreshToken = createAndPersistRefreshToken(user);

        return authMapper.toAuthResponse(user, newAccessToken, newRefreshToken, accessTokenExpirationMs / 1000);
    }

    // ------------------------------------------------------------------
    // LOGOUT
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public void logout(RefreshTokenRequest request) {
        String tokenHash = hashToken(request.getRefreshToken());
        refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token -> {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
        });
    }

    // ------------------------------------------------------------------
    // FORGOT PASSWORD
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public void forgotPassword(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            // Invalidar tokens antigos
            passwordResetTokenRepository.invalidateAllByUserId(user.getId());

            String rawToken = UUID.randomUUID().toString();
            String tokenHash = hashToken(rawToken);

            PasswordResetToken resetToken = PasswordResetToken.builder()
                    .user(user)
                    .tokenHash(tokenHash)
                    .expiresAt(Instant.now().plusMillis(passwordResetTokenExpirationMs))
                    .used(false)
                    .build();

            passwordResetTokenRepository.save(resetToken);

            // ⚠️ Em produção, enviar por email. Em desenvolvimento, logar no console.
            log.info("Password reset token para {}: {}", email, rawToken);
        });
        // Não revelar se o email existe ou não (evitar enumeração de utilizadores)
    }

    // ------------------------------------------------------------------
    // RESET PASSWORD
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public void resetPassword(String token, String newPassword) {
        String tokenHash = hashToken(token);

        PasswordResetToken resetToken = passwordResetTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Token inválido"));

        if (resetToken.isUsed() || resetToken.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Token expirado ou já utilizado");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);

        // Revogar todas as sessões ativas
        refreshTokenRepository.revokeAllByUserId(user.getId());
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------
    private String createAndPersistRefreshToken(User user) {
        String rawToken = jwtService.generateRefreshToken(user);
        String tokenHash = hashToken(rawToken);

        RefreshToken entity = RefreshToken.builder()
                .user(user)
                .tokenHash(tokenHash)
                .expiresAt(Instant.now().plusMillis(refreshTokenExpirationMs))
                .revoked(false)
                .build();

        refreshTokenRepository.save(entity);
        return rawToken;
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 não disponível", e);
        }
    }
}