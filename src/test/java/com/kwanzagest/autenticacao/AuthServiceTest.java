package com.kwanzagest.autenticacao;

import com.kwanzagest.autenticacao.dto.request.RegisterRequest;
import com.kwanzagest.autenticacao.dto.response.AuthResponse;
import com.kwanzagest.autenticacao.mapper.AuthMapper;
import com.kwanzagest.autenticacao.repository.PasswordResetTokenRepository;
import com.kwanzagest.autenticacao.repository.RefreshTokenRepository;
import com.kwanzagest.autenticacao.service.AuthServiceImpl;
import com.kwanzagest.seguranca.JwtService;
import com.kwanzagest.utilizador.entity.Role;
import com.kwanzagest.utilizador.entity.User;
import com.kwanzagest.utilizador.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private PasswordResetTokenRepository passwordResetTokenRepository;
    @Mock private UserSettingRepository userSettingRepository;
    @Mock private NotificationPreferenceRepository notificationPreferenceRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtService jwtService;
    @Mock private AuthMapper authMapper;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void register_shouldCreateUser_whenEmailDoesNotExist() {
        RegisterRequest request = RegisterRequest.builder()
                .fullName("Teste Utilizador")
                .email("teste@kwanzagest.ao")
                .password("Kwanza2026!")
                .build();

        Role userRole = Role.builder().name("USER").build();
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(roleRepository.findByName("USER")).thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode(request.getPassword())).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(i -> {
            User u = i.getArgument(0);
            u.setId(java.util.UUID.randomUUID());
            return u;
        });
        when(jwtService.generateAccessToken(any(User.class))).thenReturn("access-token");
        when(jwtService.generateRefreshToken(any(User.class))).thenReturn("refresh-token");
        when(authMapper.toAuthResponse(any(), any(), any(), anyLong()))
                .thenReturn(AuthResponse.builder().email(request.getEmail()).build());

        AuthResponse response = authService.register(request);

        assertThat(response).isNotNull();
        assertThat(response.getEmail()).isEqualTo(request.getEmail());
        verify(userRepository).save(any(User.class));
        verify(refreshTokenRepository).save(any());
        verify(userSettingRepository).save(any());
        verify(notificationPreferenceRepository).save(any());
    }

    @Test
    void register_shouldThrow_whenEmailExists() {
        RegisterRequest request = RegisterRequest.builder()
                .email("existente@kwanzagest.ao")
                .password("Kwanza2026!")
                .build();

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("email");
    }
}