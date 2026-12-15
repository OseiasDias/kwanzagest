package com.kwanzagest.meta.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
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
public class ContributionResponse {

    private UUID id;
    private UUID goalId;
    private UUID accountId;
    private String accountName;
    private BigDecimal amount;
    private LocalDate contributionDate;
    private String description;
    private Instant createdAt;
}