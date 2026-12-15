package com.kwanzagest.conta.service;

import com.kwanzagest.conta.dto.request.CreateAccountRequest;
import com.kwanzagest.conta.dto.request.UpdateAccountRequest;
import com.kwanzagest.conta.dto.response.AccountResponse;
import com.kwanzagest.conta.entity.FinancialAccount;
import com.kwanzagest.conta.mapper.AccountMapper;
import com.kwanzagest.conta.repository.FinancialAccountRepository;
import com.kwanzagest.utilizador.entity.User;
import com.kwanzagest.utilizador.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FinancialAccountServiceImpl implements FinancialAccountService {

    private final FinancialAccountRepository accountRepository;
    private final UserRepository userRepository;
    private final AccountMapper accountMapper;

    // ------------------------------------------------------------------
    // CREATE
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public AccountResponse create(CreateAccountRequest request) {
        User user = getAuthenticatedUser();

        if (accountRepository.existsByNameAndUserId(request.getName(), user.getId())) {
            throw new IllegalArgumentException("Já existe uma conta com este nome");
        }

        FinancialAccount account = accountMapper.toEntity(request, user);
        FinancialAccount saved = accountRepository.save(account);

        log.info("Conta '{}' criada para o utilizador {}", saved.getName(), user.getEmail());
        return accountMapper.toResponse(saved);
    }

    // ------------------------------------------------------------------
    // LIST
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> listAll() {
        User user = getAuthenticatedUser();
        return accountRepository.findAllByUserIdAndActiveTrue(user.getId()).stream()
                .map(accountMapper::toResponse)
                .toList();
    }

    // ------------------------------------------------------------------
    // GET BY ID
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public AccountResponse getById(UUID id) {
        User user = getAuthenticatedUser();
        FinancialAccount account = accountRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada"));
        return accountMapper.toResponse(account);
    }

    // ------------------------------------------------------------------
    // UPDATE
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public AccountResponse update(UUID id, UpdateAccountRequest request) {
        User user = getAuthenticatedUser();
        FinancialAccount account = accountRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada"));

        // Verificar unicidade do nome se estiver a mudar
        if (request.getName() != null && !request.getName().equals(account.getName())) {
            if (accountRepository.existsByNameAndUserId(request.getName(), user.getId())) {
                throw new IllegalArgumentException("Já existe uma conta com este nome");
            }
        }

        // Alterar moeda com saldo diferente de zero é proibido (RN: isolamento de moeda)
        if (request.getCurrency() != null
                && !request.getCurrency().equals(account.getCurrency())
                && account.getCurrentBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalStateException("Não é possível alterar a moeda de uma conta com saldo não nulo");
        }

        accountMapper.applyUpdate(account, request);
        FinancialAccount saved = accountRepository.save(account);
        return accountMapper.toResponse(saved);
    }

    // ------------------------------------------------------------------
    // DEACTIVATE (soft delete)
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public void deactivate(UUID id) {
        User user = getAuthenticatedUser();
        FinancialAccount account = accountRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada"));

        if (account.getCurrentBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalStateException("Não é possível desativar uma conta com saldo não nulo");
        }

        account.setActive(false);
        accountRepository.save(account);
        log.info("Conta '{}' desativada para o utilizador {}", account.getName(), user.getEmail());
    }

    // ------------------------------------------------------------------
    // CONSOLIDATED BALANCE
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getConsolidatedBalance() {
        User user = getAuthenticatedUser();
        return accountRepository.findAllByUserIdAndActiveTrue(user.getId()).stream()
                .filter(a -> "AOA".equals(a.getCurrency()))  // só contas na moeda base
                .map(FinancialAccount::getCurrentBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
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