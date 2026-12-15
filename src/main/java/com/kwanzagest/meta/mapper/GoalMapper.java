package com.kwanzagest.meta.mapper;

import com.kwanzagest.meta.dto.request.CreateGoalRequest;
import com.kwanzagest.meta.dto.response.ContributionResponse;
import com.kwanzagest.meta.dto.response.GoalResponse;
import com.kwanzagest.meta.entity.GoalContribution;
import com.kwanzagest.meta.entity.SavingsGoal;
import com.kwanzagest.utilizador.entity.User;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class GoalMapper {

    public SavingsGoal toEntity(CreateGoalRequest request, User user) {
        return SavingsGoal.builder()
                .user(user)
                .name(request.getName().trim())
                .description(request.getDescription())
                .targetAmount(request.getTargetAmount())
                .currentAmount(BigDecimal.ZERO)
                .currency(request.getCurrency() != null ? request.getCurrency() : "AOA")
                .startDate(request.getStartDate())
                .targetDate(request.getTargetDate())
                .build();
    }

    public GoalResponse toResponse(SavingsGoal goal) {
        BigDecimal progress = calculatePercentage(goal.getCurrentAmount(), goal.getTargetAmount());
        return GoalResponse.builder()
                .id(goal.getId())
                .name(goal.getName())
                .description(goal.getDescription())
                .targetAmount(goal.getTargetAmount())
                .currentAmount(goal.getCurrentAmount())
                .currency(goal.getCurrency())
                .startDate(goal.getStartDate())
                .targetDate(goal.getTargetDate())
                .status(goal.getStatus())
                .progressPercentage(progress)
                .createdAt(goal.getCreatedAt())
                .updatedAt(goal.getUpdatedAt())
                .build();
    }

    public ContributionResponse toContributionResponse(GoalContribution contribution) {
        return ContributionResponse.builder()
                .id(contribution.getId())
                .goalId(contribution.getGoal().getId())
                .accountId(contribution.getAccount().getId())
                .accountName(contribution.getAccount().getName())
                .amount(contribution.getAmount())
                .contributionDate(contribution.getContributionDate())
                .description(contribution.getDescription())
                .createdAt(contribution.getCreatedAt())
                .build();
    }

    private BigDecimal calculatePercentage(BigDecimal part, BigDecimal total) {
        if (total == null || total.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return part.multiply(BigDecimal.valueOf(100))
                .divide(total, 2, RoundingMode.HALF_UP);
    }
}