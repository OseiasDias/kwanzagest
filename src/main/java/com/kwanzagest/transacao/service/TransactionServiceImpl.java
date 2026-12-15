package com.kwanzagest.transacao.service;

import com.kwanzagest.categoria.entity.Category;
import com.kwanzagest.categoria.enums.CategoryType;
import com.kwanzagest.categoria.repository.CategoryRepository;
import com.kwanzagest.comum.dto.PageResponse;
import com.kwanzagest.conta.entity.FinancialAccount;
import com.kwanzagest.conta.repository.FinancialAccountRepository;
import com.kwanzagest.transacao.dto.request.CreateTransactionRequest;
import com.kwanzagest.transacao.dto.request.UpdateTransactionRequest;
import com.kwanzagest.transacao.dto.response.TransactionResponse;
import com.kwanzagest.transacao.entity.Transaction;
import com.kwanzagest.transacao.enums.TransactionStatus;
import com.kwanzagest.transacao.enums.TransactionType;
import com.kwanzagest.transacao.mapper.TransactionMapper;
import com.kwanzagest.transacao.repository.TransactionRepository;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final FinancialAccountRepository accountRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final TransactionMapper transactionMapper;

    // ------------------------------------------------------------------
    // CREATE — implementa RN01 e RN02
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public TransactionResponse create(CreateTransactionRequest request) {
        User user = getAuthenticatedUser();

        // 1. Obter conta com lock pessimista (atomicidade — RN01/RN02)
        FinancialAccount account = accountRepository
                .findByIdAndUserIdForUpdate(request.getAccountId(), user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada"));

        if (!account.isActive()) {
            throw new IllegalStateException("Conta não está ativa");
        }

        // 2. Validar categoria (RN04: tipo deve corresponder)
        Category category = categoryRepository
                .findVisibleByIdForUser(request.getCategoryId(), user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada"));

        if (!category.isActive()) {
            throw new IllegalStateException("Categoria não está ativa");
        }

        CategoryType expectedCategoryType = request.getType() == TransactionType.INCOME
                ? CategoryType.INCOME : CategoryType.EXPENSE;
        if (category.getType() != expectedCategoryType) {
            throw new IllegalArgumentException(
                    "A categoria '" + category.getName() + "' é do tipo " + category.getType()
                    + " e não pode ser usada em transações do tipo " + request.getType());
        }

        // 3. RN02: verificar saldo suficiente para despesa
        if (request.getType() == TransactionType.EXPENSE
                && account.getCurrentBalance().compareTo(request.getAmount()) < 0) {
            throw new IllegalStateException("Saldo insuficiente na conta '" + account.getName() + "'");
        }

        // 4. Criar transação
        Transaction transaction = transactionMapper.toEntity(request, user, account, category);
        Transaction saved = transactionRepository.save(transaction);

        // 5. Atualizar saldo (RN01)
        if (request.getType() == TransactionType.INCOME) {
            account.setCurrentBalance(account.getCurrentBalance().add(request.getAmount()));
        } else {
            account.setCurrentBalance(account.getCurrentBalance().subtract(request.getAmount()));
        }
        accountRepository.save(account);

        log.info("Transação {} criada: {} {} na conta '{}'",
                saved.getId(), saved.getType(), saved.getAmount(), account.getName());

        return transactionMapper.toResponse(saved);
    }

    // ------------------------------------------------------------------
    // LIST — paginado com filtros
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public PageResponse<TransactionResponse> list(UUID accountId,
                                                  UUID categoryId,
                                                  TransactionType type,
                                                  TransactionStatus status,
                                                  LocalDate startDate,
                                                  LocalDate endDate,
                                                  Pageable pageable) {
        User user = getAuthenticatedUser();
        Page<Transaction> page = transactionRepository.search(
                user.getId(), accountId, categoryId, type, status, startDate, endDate, pageable);
        return PageResponse.from(page.map(transactionMapper::toResponse));
    }

    // ------------------------------------------------------------------
    // GET BY ID
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public TransactionResponse getById(UUID id) {
        User user = getAuthenticatedUser();
        Transaction t = transactionRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Transação não encontrada"));
        return transactionMapper.toResponse(t);
    }

    // ------------------------------------------------------------------
    // UPDATE — reverte o saldo antigo e aplica o novo
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public TransactionResponse update(UUID id, UpdateTransactionRequest request) {
        User user = getAuthenticatedUser();

        Transaction transaction = transactionRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Transação não encontrada"));

        if (transaction.getStatus() == TransactionStatus.CANCELLED) {
            throw new IllegalStateException("Não é possível atualizar uma transação cancelada");
        }

        // Bloquear a conta (pessimistic write)
        FinancialAccount account = accountRepository
                .findByIdAndUserIdForUpdate(transaction.getAccount().getId(), user.getId())
                .orElseThrow(() -> new IllegalStateException("Conta não encontrada"));

        // 1. Reverter o efeito antigo no saldo
        BigDecimal oldAmount = transaction.getAmount();
        if (transaction.getType() == TransactionType.INCOME) {
            account.setCurrentBalance(account.getCurrentBalance().subtract(oldAmount));
        } else {
            account.setCurrentBalance(account.getCurrentBalance().add(oldAmount));
        }

        // 2. Resolver nova categoria (se aplicável)
        Category newCategory = null;
        if (request.getCategoryId() != null
                && !request.getCategoryId().equals(transaction.getCategory().getId())) {
            newCategory = categoryRepository
                    .findVisibleByIdForUser(request.getCategoryId(), user.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada"));

            CategoryType expected = transaction.getType() == TransactionType.INCOME
                    ? CategoryType.INCOME : CategoryType.EXPENSE;
            if (newCategory.getType() != expected) {
                throw new IllegalArgumentException(
                        "A categoria não corresponde ao tipo da transação");
            }
        }

        // 3. Aplicar alterações no objeto
        transactionMapper.applyUpdateWithCategory(transaction, request, newCategory);

        // 4. RN02: validar saldo para o novo valor
        if (transaction.getType() == TransactionType.EXPENSE
                && account.getCurrentBalance().compareTo(transaction.getAmount()) < 0) {
            throw new IllegalStateException("Saldo insuficiente após atualização");
        }

        // 5. Aplicar o novo efeito no saldo
        if (transaction.getType() == TransactionType.INCOME) {
            account.setCurrentBalance(account.getCurrentBalance().add(transaction.getAmount()));
        } else {
            account.setCurrentBalance(account.getCurrentBalance().subtract(transaction.getAmount()));
        }

        accountRepository.save(account);
        Transaction saved = transactionRepository.save(transaction);

        log.info("Transação {} atualizada", saved.getId());
        return transactionMapper.toResponse(saved);
    }

    // ------------------------------------------------------------------
    // CANCEL — reverte saldo e marca como CANCELLED (RN01)
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public void cancel(UUID id) {
        User user = getAuthenticatedUser();

        Transaction transaction = transactionRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Transação não encontrada"));

        if (transaction.getStatus() == TransactionStatus.CANCELLED) {
            throw new IllegalStateException("Transação já está cancelada");
        }

        // Bloquear a conta
        FinancialAccount account = accountRepository
                .findByIdAndUserIdForUpdate(transaction.getAccount().getId(), user.getId())
                .orElseThrow(() -> new IllegalStateException("Conta não encontrada"));

        // Reverter saldo
        if (transaction.getType() == TransactionType.INCOME) {
            account.setCurrentBalance(account.getCurrentBalance().subtract(transaction.getAmount()));
        } else {
            account.setCurrentBalance(account.getCurrentBalance().add(transaction.getAmount()));
        }

        transaction.setStatus(TransactionStatus.CANCELLED);

        accountRepository.save(account);
        transactionRepository.save(transaction);

        log.info("Transação {} cancelada e saldo revertido", id);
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