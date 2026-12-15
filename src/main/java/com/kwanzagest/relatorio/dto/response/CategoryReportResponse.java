package com.kwanzagest.relatorio.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.kwanzagest.categoria.enums.CategoryType;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CategoryReportResponse {

    private CategoryType type; // EXPENSE ou INCOME
    private BigDecimal total;
    private List<CategoryEntry> entries;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CategoryEntry {
        private UUID categoryId;
        private String categoryName;
        private String color;
        private String icon;
        private BigDecimal amount;
        private BigDecimal percentage; // do total
        private long transactionCount;
    }
}