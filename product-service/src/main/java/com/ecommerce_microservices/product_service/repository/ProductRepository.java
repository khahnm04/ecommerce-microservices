package com.ecommerce_microservices.product_service.repository;

import com.ecommerce_microservices.product_service.entity.Product;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {

    @EntityGraph(attributePaths = "categories")
    Optional<Product> findByIdAndDeletedAtIsNull(UUID id);

    Optional<Product> findByIdAndDeletedAtIsNotNull(UUID id);

    @Query("""
        SELECT p FROM Product p
        LEFT JOIN FETCH p.variants v
        LEFT JOIN FETCH v.attributeValues av
        LEFT JOIN FETCH av.attribute
        WHERE p.id = :id AND p.deletedAt IS NULL
    """)
    Optional<Product>  findWithVariantsById(UUID id);

}
