package com.kwanzagest.categoria.service;

import com.kwanzagest.categoria.dto.request.CreateCategoryRequest;
import com.kwanzagest.categoria.dto.request.UpdateCategoryRequest;
import com.kwanzagest.categoria.dto.response.CategoryResponse;
import com.kwanzagest.categoria.entity.Category;
import com.kwanzagest.categoria.enums.CategoryType;
import com.kwanzagest.categoria.mapper.CategoryMapper;
import com.kwanzagest.categoria.repository.CategoryRepository;
import com.kwanzagest.utilizador.entity.User;
import com.kwanzagest.utilizador.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final CategoryMapper categoryMapper;

    // ------------------------------------------------------------------
    // CREATE
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public CategoryResponse create(CreateCategoryRequest request) {
        User user = getAuthenticatedUser();

        if (categoryRepository.existsByNameAndTypeForScope(
                request.getName().trim(), request.getType(), user.getId())) {
            throw new IllegalArgumentException(
                    "Já existe uma categoria com este nome para o tipo " + request.getType());
        }

        Category category = categoryMapper.toEntity(request, user);
        Category saved = categoryRepository.save(category);

        log.info("Categoria '{}' ({}) criada para o utilizador {}",
                saved.getName(), saved.getType(), user.getEmail());
        return categoryMapper.toResponse(saved);
    }

    // ------------------------------------------------------------------
    // LIST (com filtro opcional por tipo)
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> listAll(CategoryType type) {
        User user = getAuthenticatedUser();
        List<Category> categories = (type == null)
                ? categoryRepository.findVisibleForUser(user.getId())
                : categoryRepository.findVisibleForUserByType(user.getId(), type);

        return categories.stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    // ------------------------------------------------------------------
    // GET BY ID
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getById(UUID id) {
        User user = getAuthenticatedUser();
        Category category = categoryRepository.findVisibleByIdForUser(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada"));
        return categoryMapper.toResponse(category);
    }

    // ------------------------------------------------------------------
    // UPDATE (apenas categorias personalizadas do utilizador)
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public CategoryResponse update(UUID id, UpdateCategoryRequest request) {
        User user = getAuthenticatedUser();
        Category category = categoryRepository.findVisibleByIdForUser(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada"));

        // RN04: categorias predefinidas não podem ser alteradas pelos utilizadores
        if (category.isDefault()) {
            throw new IllegalStateException(
                    "Categorias predefinidas não podem ser alteradas");
        }

        // Verificar unicidade do nome se estiver a mudar
        if (request.getName() != null
                && !request.getName().trim().equalsIgnoreCase(category.getName())) {
            if (categoryRepository.existsByNameAndTypeForScope(
                    request.getName().trim(), category.getType(), user.getId())) {
                throw new IllegalArgumentException("Já existe uma categoria com este nome");
            }
        }

        categoryMapper.applyUpdate(category, request);
        Category saved = categoryRepository.save(category);
        return categoryMapper.toResponse(saved);
    }

    // ------------------------------------------------------------------
    // DEACTIVATE (soft delete)
    // ------------------------------------------------------------------
    @Override
    @Transactional
    public void deactivate(UUID id) {
        User user = getAuthenticatedUser();
        Category category = categoryRepository.findVisibleByIdForUser(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada"));

        // RN04: categorias predefinidas não podem ser eliminadas
        if (category.isDefault()) {
            throw new IllegalStateException(
                    "Categorias predefinidas não podem ser eliminadas");
        }

        category.setActive(false);
        categoryRepository.save(category);
        log.info("Categoria '{}' desativada para o utilizador {}",
                category.getName(), user.getEmail());
    }

    // ------------------------------------------------------------------
    // LIST DEFAULTS (predefinidas, visíveis a todos)
    // ------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> listDefaults() {
        return categoryRepository.findAll().stream()
                .filter(Category::isDefault)
                .filter(Category::isActive)
                .map(categoryMapper::toResponse)
                .toList();
    }

    // ------------------------------------------------------------------
    // Auxiliar
    // ------------------------------------------------------------------
    private User getAuthenticatedUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email;
        if (principal instanceof UserDetails userDetails) {
            email = userDetails.getUsername();
        } else if (principal instanceof String s) {
            email = s;
        } else {
            throw new IllegalStateException("Utilizador autenticado não encontrado no contexto");
        }
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Utilizador não encontrado: " + email));
    }
}