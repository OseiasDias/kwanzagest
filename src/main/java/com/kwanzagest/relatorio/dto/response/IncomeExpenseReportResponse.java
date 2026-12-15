package com.kwanzagest.relatorio.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class IncomeExpenseReportResponse {

    private String groupBy; // DAY, WEEK, MONTH, YEAR
    private List<PeriodEntry> entries;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PeriodEntry {
        private String period;          // ex.: "2025-12", "2025-W50", "2025-12-15"
        private BigDecimal income;
        private BigDecimal expense;
        private BigDecimal net;         // income - expense
        private long transactionCount;
    }
}