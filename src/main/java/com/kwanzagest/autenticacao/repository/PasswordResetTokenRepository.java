package com.kwanzagest.autenticacao.repository;

import com.kwanzagest.autenticacao.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetTokenRepository, UUID> {

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);
}