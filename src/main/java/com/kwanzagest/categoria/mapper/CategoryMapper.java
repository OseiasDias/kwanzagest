package com.kwanzagest.categoria.mapper;

import com.kwanzagest.categoria.dto.request.CreateCategoryRequest;
import com.kwanzagest.categoria.dto.request.UpdateCategoryRequest;
import com.kwanzagest.categoria.dto.response.CategoryResponse;
import com.kwanzagest.categoria.entity.Category;
import com.kwanzagest.utilizador.entity.User;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public Category toEntity(CreateCategoryRequest request, User user) {
        return Category.builder()
                .user(user)
                .name(request.getName().trim())
                .description(request.getDescription())
                .type(request.getType())
                .icon(request.getIcon())
                .color(request.getColor())
                .isDefault(false)
                .active(true)
                .build();
    }

    public CategoryResponse toResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .type(category.getType())
                .icon(category.getIcon())
                .color(category.getColor())
                .isDefault(category.isDefault())
                .active(category.isActive())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }

    public void applyUpdate(Category category, UpdateCategoryRequest request) {
        if (request.getName() != null) {
            category.setName(request.getName().trim());
        }
        if (request.getDescription() != null) {
            category.setDescription(request.getDescription());
        }
        if (request.getIcon() != null) {
            category.setIcon(request.getIcon());
        }
        if (request.getColor() != null) {
            category.setColor(request.getColor());
        }
    }
}