package com.ecommerce_microservices.product_service.repository;

import com.ecommerce_microservices.product_service.entity.Category;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.jspecify.annotations.NonNull;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID>, JpaSpecificationExecutor<Category> {

    boolean existsByParentId(UUID parentId);

    @EntityGraph(attributePaths = {"parent"})
    Optional<Category> findByIdAndDeletedAtIsNull(UUID id);

    Optional<Category> findByIdAndDeletedAtIsNotNull(UUID id);

    @NonNull
    @Override
    @EntityGraph(attributePaths = {"parent"})
    Page<Category> findAll(@NonNull Specification<Category> spec, @NonNull  Pageable pageable);

    @Query(value = """
        WITH RECURSIVE ancestors AS (
            SELECT id, parent_id FROM categories WHERE id = :parentId
            UNION
            SELECT c.id, c.parent_id
            FROM categories c
            JOIN ancestors a ON c.id = a.parent_id
        )
        SELECT NOT EXISTS (SELECT 1 FROM ancestors WHERE id = :id)
    """, nativeQuery = true)
    boolean isParentValid(UUID id, UUID parentId);

}
