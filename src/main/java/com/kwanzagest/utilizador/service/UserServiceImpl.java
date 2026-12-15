package com.kwanzagest.utilizador.service;

import com.kwanzagest.seguranca.CustomUserDetailsService;
import com.kwanzagest.utilizador.dto.request.UpdateUserRequest;
import com.kwanzagest.utilizador.dto.response.UserResponse;
import com.kwanzagest.utilizador.entity.User;
import com.kwanzagest.utilizador.enums.UserStatus;
import com.kwanzagest.utilizador.mapper.UserMapper;
import com.kwanzagest.utilizador.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser() {
        User user = getAuthenticatedUser();
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateCurrentUser(UpdateUserRequest request) {
        User user = getAuthenticatedUser();

        // Se o email estiver a mudar, verificar unicidade
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new IllegalArgumentException("Já existe um utilizador com este email");
            }
        }

        userMapper.applyUpdate(user, request);
        User saved = userRepository.save(user);
        return userMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilizador não encontrado"));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void deactivateCurrentUser() {
        User user = getAuthenticatedUser();
        user.setStatus(UserStatus.INACTIVE);
        userRepository.save(user);
        log.info("Utilizador {} desativado", user.getEmail());
    }

    // ------------------------------------------------------------------
    // Auxiliar: obter utilizador autenticado do SecurityContext
    // ------------------------------------------------------------------
    private User getAuthenticatedUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        String email;
        if (principal instanceof UserDetails userDetails) {
            email = userDetails.getUsername();
        } else if (principal instanceof String s) {
            email = s;
        } else {
            throw new UsernameNotFoundException("Utilizador autenticado não encontrado no contexto");
        }

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilizador não encontrado: " + email));
    }
}