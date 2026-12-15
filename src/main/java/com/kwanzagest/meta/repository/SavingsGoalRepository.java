package com.kwanzagest.meta.repository;

import com.kwanzagest.meta.entity.SavingsGoal;
import com.kwanzagest.meta.enums.GoalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SavingsGoalRepository extends JpaRepository<SavingsGoal, UUID> {

    List<SavingsGoal> findAllByUserIdOrderByCreatedAtDesc(UUID userId);

    List<SavingsGoal> findAllByUserIdAndStatus(UUID userId, GoalStatus status);

    Optional<SavingsGoal> findByIdAndUserId(UUID id, UUID userId);

    boolean existsByNameAndUserIdAndStatus(String name, UUID userId, GoalStatus status);
}