package com.kwanzagest.categoria.repository;

import com.kwanzagest.categoria.entity.Category;
import com.kwanzagest.categoria.enums.CategoryType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

    /**
     * Categorias visíveis para o utilizador:
     * - predefinidas globais (user_id NULL, is_default TRUE)
     * - personalizadas do próprio utilizador
     * Apenas ativas.
     */
    @Query("""
            SELECT c FROM Category c
            WHERE c.active = true
              AND (c.user.id = :userId OR (c.user IS NULL AND c.isDefault = true))
            ORDER BY c.type, c.name
            """)
    List<Category> findVisibleForUser(@Param("userId") UUID userId);

    /**
     * Categorias visíveis filtradas por tipo (INCOME/EXPENSE).
     */
    @Query("""
            SELECT c FROM Category c
            WHERE c.active = true
              AND c.type = :type
              AND (c.user.id = :userId OR (c.user IS NULL AND c.isDefault = true))
            ORDER BY c.name
            """)
    List<Category> findVisibleForUserByType(@Param("userId") UUID userId,
                                            @Param("type") CategoryType type);

    /**
     * Consulta uma categoria que seja visível para o utilizador (predefinida ou sua).
     */
    @Query("""
            SELECT c FROM Category c
            WHERE c.id = :id
              AND (c.user.id = :userId OR (c.user IS NULL AND c.isDefault = true))
            """)
    Optional<Category> findVisibleByIdForUser(@Param("id") UUID id,
                                              @Param("userId") UUID userId);

    /**
     * Verifica se já existe uma categoria com o mesmo nome e tipo para o utilizador
     * (ou predefinida, se user_id for NULL).
     */
    @Query("""
            SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END
            FROM Category c
            WHERE LOWER(c.name) = LOWER(:name)
              AND c.type = :type
              AND (
                    (:userId IS NULL AND c.user IS NULL AND c.isDefault = true)
                 OR (:userId IS NOT NULL AND c.user.id = :userId)
              )
            """)
    boolean existsByNameAndTypeForScope(@Param("name") String name,
                                        @Param("type") CategoryType type,
                                        @Param("userId") UUID userId);
}