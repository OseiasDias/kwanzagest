package com.kwanzagest.categoria.service;

import com.kwanzagest.categoria.dto.request.CreateCategoryRequest;
import com.kwanzagest.categoria.dto.request.UpdateCategoryRequest;
import com.kwanzagest.categoria.dto.response.CategoryResponse;
import com.kwanzagest.categoria.enums.CategoryType;

import java.util.List;
import java.util.UUID;

public interface CategoryService {

    CategoryResponse create(CreateCategoryRequest request);

    List<CategoryResponse> listAll(CategoryType type);

    CategoryResponse getById(UUID id);

    CategoryResponse update(UUID id, UpdateCategoryRequest request);

    void deactivate(UUID id);

    List<CategoryResponse> listDefaults();
}