package com.kwanzagest.meta.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.kwanzagest.meta.enums.GoalStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GoalResponse {

    private UUID id;
    private String name;
    private String description;
    private BigDecimal targetAmount;
    private BigDecimal currentAmount;
    private String currency;
    private LocalDate startDate;
    private LocalDate targetDate;
    private GoalStatus status;
    private BigDecimal progressPercentage;
    private Instant createdAt;
    private Instant updatedAt;
}