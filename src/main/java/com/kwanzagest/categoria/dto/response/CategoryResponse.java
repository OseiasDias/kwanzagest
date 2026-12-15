package com.kwanzagest.categoria.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.kwanzagest.categoria.enums.CategoryType;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CategoryResponse {

    private UUID id;
    private String name;
    private String description;
    private CategoryType type;
    private String icon;
    private String color;
    private boolean isDefault;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;
}