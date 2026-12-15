package com.kwanzagest.categoria.controller;

import com.kwanzagest.categoria.dto.request.CreateCategoryRequest;
import com.kwanzagest.categoria.dto.request.UpdateCategoryRequest;
import com.kwanzagest.categoria.dto.response.CategoryResponse;
import com.kwanzagest.categoria.enums.CategoryType;
import com.kwanzagest.categoria.service.CategoryService;
import com.kwanzagest.comum.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Categorias", description = "Gestão de categorias de receitas e despesas")
@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class CategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "Criar nova categoria personalizada")
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<CategoryResponse>> create(
            @Valid @RequestBody CreateCategoryRequest request) {
        CategoryResponse response = categoryService.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Categoria criada com sucesso", response));
    }

    @Operation(summary = "Listar categorias visíveis (predefinidas + personalizadas). Filtro opcional por tipo.")
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> listAll(
            @RequestParam(required = false) CategoryType type) {
        return ResponseEntity.ok(ApiResponse.ok(categoryService.listAll(type)));
    }

    @Operation(summary = "Listar apenas categorias predefinidas")
    @GetMapping("/defaults")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> listDefaults() {
        return ResponseEntity.ok(ApiResponse.ok(categoryService.listDefaults()));
    }

    @Operation(summary = "Consultar categoria por ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<CategoryResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(categoryService.getById(id)));
    }

    @Operation(summary = "Atualizar categoria personalizada")
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<CategoryResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Categoria atualizada com sucesso",
                categoryService.update(id, request)));
    }

    @Operation(summary = "Desativar categoria personalizada (soft delete)")
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> deactivate(@PathVariable UUID id) {
        categoryService.deactivate(id);
        return ResponseEntity.ok(ApiResponse.ok("Categoria desativada com sucesso", null));
    }
}