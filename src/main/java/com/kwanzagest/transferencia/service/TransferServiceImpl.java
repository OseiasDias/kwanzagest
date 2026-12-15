package com.kwanzagest.transferencia.service;

import com.kwanzagest.comum.dto.PageResponse;
import com.kwanzagest.conta.entity.FinancialAccount;
import com.kwanzagest.conta.repository.FinancialAccountRepository;
import com.kwanzagest.transferencia.dto.request.CreateTransferRequest;
import com.kwanzagest.transferencia.dto.response.TransferResponse;
import com.kwanzagest.transferencia.entity.Transfer;
import com.kwanzagest.transferencia.enums.TransferStatus;
import com.kwanzagest.transferencia.mapper.TransferMapper;
import com.kwanzagest.transferencia.repository.TransferRepository;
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
public class TransferServiceImpl implements TransferService {

    private final TransferRepository transferRepository;
    private final FinancialAccountRepository accountRepository;
    private final UserRepository userRepository;
    private final TransferMapper transferMapper;

    // ------------------------------------------------------------------
    // CREATE — RN06 (atómica + bloqueio pessimista nas duas contas)
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public TransferResponse create(CreateTransferRequest request) {
        User user = getAuthenticatedUser();

        // 1. RN06: contas de origem e destino devem ser diferentes
        if (request.getSourceAccountId().equals(request.getDestinationAccountId())) {
            throw new IllegalArgumentException(
                    "A conta de origem e a conta de destino devem ser diferentes");
        }

        // 2. RN06: valor > 0 (já validado pelo @DecimalMin, mas reforçamos)
        if (request.getAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor da transferência deve ser superior a zero");
        }

        // 3. Obter as duas contas com bloqueio pessimista (evitar condições de corrida)
        FinancialAccount source = accountRepository
                .findByIdAndUserIdForUpdate(request.getSourceAccountId(), user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Conta de origem não encontrada"));

        FinancialAccount destination = accountRepository
                .findByIdAndUserIdForUpdate(request.getDestinationAccountId(), user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Conta de destino não encontrada"));

        // 4. Validações de estado e coerência
        if (!source.isActive()) {
            throw new IllegalStateException("Conta de origem não está ativa");
        }
        if (!destination.isActive()) {
            throw new IllegalStateException("Conta de destino não está ativa");
        }
        if (!source.getCurrency().equals(destination.getCurrency())) {
            throw new IllegalStateException(
                    "As contas de origem e destino têm de ter a mesma moeda");
        }

        // 5. RN02: saldo suficiente na origem
        if (source.getCurrentBalance().compareTo(request.getAmount()) < 0) {
            throw new IllegalStateException(
                    "Saldo insuficiente na conta de origem '" + source.getName() + "'");
        }

        // 6. Criar a transferência
        Transfer transfer = transferMapper.toEntity(request, user, source, destination);
        Transfer saved = transferRepository.save(transfer);

        // 7. Atualizar saldos (atómico — tudo dentro do mesmo @Transactional)
        source.setCurrentBalance(source.getCurrentBalance().subtract(request.getAmount()));
        destination.setCurrentBalance(destination.getCurrentBalance().add(request.getAmount()));

        accountRepository.save(source);
        accountRepository.save(destination);

        log.info("Transferência {} criada: {} {} de '{}' para '{}'",
                saved.getId(), saved.getAmount(), source.getCurrency(),
                source.getName(), destination.getName());

        return transferMapper.toResponse(saved);
    }

    // ------------------------------------------------------------------
    // LIST
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public PageResponse<TransferResponse> list(UUID accountId,
                                               TransferStatus status,
                                               Instant startDate,
                                               Instant endDate,
                                               Pageable pageable) {
        User user = getAuthenticatedUser();
        Page<Transfer> page = transferRepository.search(
                user.getId(), accountId, status, startDate, endDate, pageable);
        return PageResponse.from(page.map(transferMapper::toResponse));
    }

    // ------------------------------------------------------------------
    // GET BY ID
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public TransferResponse getById(UUID id) {
        User user = getAuthenticatedUser();
        Transfer transfer = transferRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Transferência não encontrada"));
        return transferMapper.toResponse(transfer);
    }

    // ------------------------------------------------------------------
    // CANCEL — reverte saldos (só COMPLETED)
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public void cancel(UUID id) {
        User user = getAuthenticatedUser();

        Transfer transfer = transferRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Transferência não encontrada"));

        if (transfer.getStatus() == TransferStatus.CANCELLED) {
            throw new IllegalStateException("Transferência já está cancelada");
        }

        // Bloquear as duas contas
        FinancialAccount source = accountRepository
                .findByIdAndUserIdForUpdate(transfer.getSourceAccount().getId(), user.getId())
                .orElseThrow(() -> new IllegalStateException("Conta de origem não encontrada"));

        FinancialAccount destination = accountRepository
                .findByIdAndUserIdForUpdate(transfer.getDestinationAccount().getId(), user.getId())
                .orElseThrow(() -> new IllegalStateException("Conta de destino não encontrada"));

        // Reverter saldos: origem recebe de volta, destino perde
        source.setCurrentBalance(source.getCurrentBalance().add(transfer.getAmount()));
        destination.setCurrentBalance(destination.getCurrentBalance().subtract(transfer.getAmount()));

        transfer.setStatus(TransferStatus.CANCELLED);

        accountRepository.save(source);
        accountRepository.save(destination);
        transferRepository.save(transfer);

        log.info("Transferência {} cancelada e saldos revertidos", id);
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