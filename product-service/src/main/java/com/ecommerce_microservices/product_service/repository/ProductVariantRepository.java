package com.ecommerce_microservices.product_service.repository;

import com.ecommerce_microservices.product_service.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, UUID> {

    @EntityGraph(attributePaths = {"product"})
    List<ProductVariant> findAllByIdIn(Set<UUID> productVariantIds);

    @Modifying
    @Query("""
        UPDATE ProductVariant pv
        SET pv.stockQuantity = pv.stockQuantity - :quantity
        WHERE pv.id = :productVariantId
        AND pv.stockQuantity >= :quantity
    """)
    int deductStockQuantity(UUID productVariantId, int quantity);

}
