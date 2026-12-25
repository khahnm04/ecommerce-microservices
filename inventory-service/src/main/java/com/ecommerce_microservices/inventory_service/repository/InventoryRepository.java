package com.ecommerce_microservices.inventory_service.repository;

import com.ecommerce_microservices.inventory_service.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, UUID> {

    List<Inventory> findAllByProductVariantIdIn(List<UUID> productVariantIds);

    @Modifying
    @Query("""
        UPDATE Inventory i
        SET i.stockQuantity = i.stockQuantity - :quantity
        WHERE i.productVariantId = :productVariantId
        AND i.stockQuantity >= :quantity
    """)
    int deductStockQuantity(UUID productVariantId, int quantity);

}
