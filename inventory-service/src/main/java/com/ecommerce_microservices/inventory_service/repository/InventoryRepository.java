package com.ecommerce_microservices.inventory_service.repository;

import com.ecommerce_microservices.inventory_service.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, UUID> {

    List<Inventory> findAllByProductVariantIdIn(List<UUID> productVariantIds);

}
