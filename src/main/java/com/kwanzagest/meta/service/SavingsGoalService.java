package com.kwanzagest.meta.service;

import com.kwanzagest.meta.dto.request.CreateContributionRequest;
import com.kwanzagest.meta.dto.request.CreateGoalRequest;
import com.kwanzagest.meta.dto.response.ContributionResponse;
import com.kwanzagest.meta.dto.response.GoalResponse;
import com.kwanzagest.meta.enums.GoalStatus;

import java.util.List;
import java.util.UUID;

public interface SavingsGoalService {

    GoalResponse create(CreateGoalRequest request);

    List<GoalResponse> listAll(GoalStatus status);

    GoalResponse getById(UUID id);

    ContributionResponse addContribution(UUID goalId, CreateContributionRequest request);

    List<ContributionResponse> listContributions(UUID goalId);

    GoalResponse complete(UUID id);

    GoalResponse cancel(UUID id);
}