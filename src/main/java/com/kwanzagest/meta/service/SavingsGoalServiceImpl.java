package com.kwanzagest.meta.service;

import com.kwanzagest.conta.entity.FinancialAccount;
import com.kwanzagest.conta.repository.FinancialAccountRepository;
import com.kwanzagest.meta.dto.request.CreateContributionRequest;
import com.kwanzagest.meta.dto.request.CreateGoalRequest;
import com.kwanzagest.meta.dto.response.ContributionResponse;
import com.kwanzagest.meta.dto.response.GoalResponse;
import com.kwanzagest.meta.entity.GoalContribution;
import com.kwanzagest.meta.entity.SavingsGoal;
import com.kwanzagest.meta.enums.GoalStatus;
import com.kwanzagest.meta.mapper.GoalMapper;
import com.kwanzagest.meta.repository.GoalContributionRepository;
import com.kwanzagest.meta.repository.SavingsGoalRepository;
import com.kwanzagest.utilizador.entity.User;
import com.kwanzagest.utilizador.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SavingsGoalServiceImpl implements SavingsGoalService {

    private final SavingsGoalRepository goalRepository;
    private final GoalContributionRepository contributionRepository;
    private final FinancialAccountRepository accountRepository;
    private final UserRepository userRepository;
    private final GoalMapper goalMapper;

    // ------------------------------------------------------------------
    // CREATE
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public GoalResponse create(CreateGoalRequest request) {
        User user = getAuthenticatedUser();

        if (request.getTargetDate() != null
                && request.getTargetDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException(
                    "A data alvo não pode ser anterior à data de início");
        }

        if (goalRepository.existsByNameAndUserIdAndStatus(
                request.getName().trim(), user.getId(), GoalStatus.IN_PROGRESS)) {
            throw new IllegalArgumentException("Já existe uma meta em progresso com este nome");
        }

        SavingsGoal goal = goalMapper.toEntity(request, user);
        SavingsGoal saved = goalRepository.save(goal);

        log.info("Meta '{}' criada para o utilizador {}", saved.getName(), user.getEmail());
        return goalMapper.toResponse(saved);
    }

    // ------------------------------------------------------------------
    // LIST
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public List<GoalResponse> listAll(GoalStatus status) {
        User user = getAuthenticatedUser();
        List<SavingsGoal> goals = (status == null)
                ? goalRepository.findAllByUserIdOrderByCreatedAtDesc(user.getId())
                : goalRepository.findAllByUserIdAndStatus(user.getId(), status);

        return goals.stream().map(goalMapper::toResponse).toList();
    }

    // ------------------------------------------------------------------
    // GET BY ID
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public GoalResponse getById(UUID id) {
        User user = getAuthenticatedUser();
        SavingsGoal goal = goalRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Meta não encontrada"));
        return goalMapper.toResponse(goal);
    }

    // ------------------------------------------------------------------
    // ADD CONTRIBUTION — atómico (RN: registar + debitar da conta)
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public ContributionResponse addContribution(UUID goalId, CreateContributionRequest request) {
        User user = getAuthenticatedUser();

        SavingsGoal goal = goalRepository.findByIdAndUserId(goalId, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Meta não encontrada"));

        if (goal.getStatus() != GoalStatus.IN_PROGRESS) {
            throw new IllegalStateException("Só é possível contribuir para metas em progresso");
        }

        // Bloquear a conta de origem (pessimistic write)
        FinancialAccount account = accountRepository
                .findByIdAndUserIdForUpdate(request.getAccountId(), user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Conta de origem não encontrada"));

        if (!account.isActive()) {
            throw new IllegalStateException("Conta de origem não está ativa");
        }

        // Validar moeda
        if (!account.getCurrency().equals(goal.getCurrency())) {
            throw new IllegalStateException(
                    "A conta de origem e a meta têm de ter a mesma moeda");
        }

        // RN02: saldo suficiente
        if (account.getCurrentBalance().compareTo(request.getAmount()) < 0) {
            throw new IllegalStateException(
                    "Saldo insuficiente na conta '" + account.getName() + "'");
        }

        // Criar contribuição
        GoalContribution contribution = GoalContribution.builder()
                .goal(goal)
                .account(account)
                .amount(request.getAmount())
                .contributionDate(request.getContributionDate())
                .description(request.getDescription())
                .build();

        GoalContribution saved = contributionRepository.save(contribution);

        // Debita da conta
        account.setCurrentBalance(account.getCurrentBalance().subtract(request.getAmount()));
        accountRepository.save(account);

        // Atualiza a meta
        goal.setCurrentAmount(goal.getCurrentAmount().add(request.getAmount()));

        // Se atingiu o objetivo, marca como COMPLETED
        if (goal.getCurrentAmount().compareTo(goal.getTargetAmount()) >= 0) {
            goal.setStatus(GoalStatus.COMPLETED);
            log.info("Meta '{}' concluída!", goal.getName());
        }

        goalRepository.save(goal);

        log.info("Contribuição de {} {} para a meta '{}' debitada da conta '{}'",
                request.getAmount(), goal.getCurrency(), goal.getName(), account.getName());

        return goalMapper.toContributionResponse(saved);
    }

    // ------------------------------------------------------------------
    // LIST CONTRIBUTIONS
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public List<ContributionResponse> listContributions(UUID goalId) {
        User user = getAuthenticatedUser();

        // Verificar que a meta pertence ao utilizador
        SavingsGoal goal = goalRepository.findByIdAndUserId(goalId, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Meta não encontrada"));

        return contributionRepository.findAllByGoalIdOrderByContributionDateDesc(goal.getId())
                .stream()
                .map(goalMapper::toContributionResponse)
                .toList();
    }

    // ------------------------------------------------------------------
    // COMPLETE
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public GoalResponse complete(UUID id) {
        User user = getAuthenticatedUser();
        SavingsGoal goal = goalRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Meta não encontrada"));

        if (goal.getStatus() == GoalStatus.COMPLETED) {
            throw new IllegalStateException("Meta já está concluída");
        }
        if (goal.getStatus() == GoalStatus.CANCELLED) {
            throw new IllegalStateException("Meta está cancelada");
        }

        goal.setStatus(GoalStatus.COMPLETED);
        goalRepository.save(goal);
        log.info("Meta '{}' marcada como concluída manualmente", goal.getName());
        return goalMapper.toResponse(goal);
    }

    // ------------------------------------------------------------------
    // CANCEL
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public GoalResponse cancel(UUID id) {
        User user = getAuthenticatedUser();
        SavingsGoal goal = goalRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Meta não encontrada"));

        if (goal.getStatus() == GoalStatus.CANCELLED) {
            throw new IllegalStateException("Meta já está cancelada");
        }

        goal.setStatus(GoalStatus.CANCELLED);
        goalRepository.save(goal);
        log.info("Meta '{}' cancelada", goal.getName());
        return goalMapper.toResponse(goal);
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