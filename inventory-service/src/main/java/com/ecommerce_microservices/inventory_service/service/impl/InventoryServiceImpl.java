package com.ecommerce_microservices.inventory_service.service.impl;

import com.ecommerce_microservices.inventory_service.exception.ErrorCode;
import com.ecommerce_microservices.inventory_service.exception.InventoryServiceException;
import com.ecommerce_microservices.inventory_service.entity.Inventory;
import com.ecommerce_microservices.inventory_service.dto.request.CreateInventoryRequest;
import com.ecommerce_microservices.inventory_service.dto.request.UpdateInventoryRequest;
import com.ecommerce_microservices.inventory_service.dto.request.CheckStockQuantityRequest;
import com.ecommerce_microservices.inventory_service.dto.request.DeductStockQuantityRequest;
import com.ecommerce_microservices.inventory_service.dto.response.CreateInventoryResponse;
import com.ecommerce_microservices.inventory_service.dto.response.UpdateInventoryResponse;
import com.ecommerce_microservices.inventory_service.dto.response.CheckStockQuantityResponse;
import com.ecommerce_microservices.inventory_service.mapper.InventoryMapper;
import com.ecommerce_microservices.inventory_service.service.InventoryService;
import com.ecommerce_microservices.inventory_service.repository.InventoryRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "INVENTORY-SERVICE")
public class InventoryServiceImpl implements InventoryService {

    private final InventoryMapper inventoryMapper;
    private final InventoryRepository inventoryRepository;

    @Override
    @Transactional
    public List<CreateInventoryResponse> createInventory(CreateInventoryRequest request) {
        List<Inventory> inventories = request.items().stream()
            .map(inventoryMapper::toInventory)
            .toList();

        List<Inventory> savedInventories = inventoryRepository.saveAll(inventories);
        log.info("Created {} inventories successfully", savedInventories.size());

        return savedInventories.stream()
            .map(inventoryMapper::toCreateInventoryResponse)
            .toList();
    }

    @Override
    @Transactional
    public List<UpdateInventoryResponse> updateInventory(UpdateInventoryRequest request) {
        List<UUID> productVariantIds = request.items().stream()
            .map(UpdateInventoryRequest.InventoryItem::productVariantId)
            .toList();

        Map<UUID, Integer> stockQuantityMap = request.items().stream()
            .collect(Collectors.toMap(
                UpdateInventoryRequest.InventoryItem::productVariantId,
                UpdateInventoryRequest.InventoryItem::stockQuantity
            ));

        List<Inventory> inventories = inventoryRepository.findAllByProductVariantIdIn(productVariantIds);
        inventories.forEach(inventory ->
            inventory.setStockQuantity(stockQuantityMap.get(inventory.getProductVariantId()))
        );

        List<Inventory> savedInventories = inventoryRepository.saveAll(inventories);
        log.info("Updated {} inventories successfully", savedInventories.size());

        return inventories.stream()
            .map(inventoryMapper::toUpdateInventoryResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CheckStockQuantityResponse> checkStockQuantity(CheckStockQuantityRequest request) {
        List<UUID> productVariantIds = request.items().stream()
            .map(CheckStockQuantityRequest.StockQuantityItem::productVariantId)
            .toList();

        Map<UUID, Integer> stockQuantityMap = inventoryRepository.findAllByProductVariantIdIn(productVariantIds)
            .stream()
            .collect(Collectors.toMap(Inventory::getProductVariantId, Inventory::getStockQuantity));

        return request.items().stream()
            .map(item -> {
                int stockQuantity = stockQuantityMap.getOrDefault(item.productVariantId(), 0);
                boolean isAvailable = stockQuantity >= item.quantity();

                return CheckStockQuantityResponse.builder()
                    .productVariantId(item.productVariantId())
                    .stockQuantity(stockQuantity)
                    .isAvailable(isAvailable)
                    .build();
            })
            .toList();
    }

    @Override
    @Transactional
    public void deductStockQuantity(DeductStockQuantityRequest request) {
        request.items().forEach(item -> {
            int result = inventoryRepository.deductStockQuantity(
                item.productVariantId(),
                item.quantity()
            );
            if(result == 0) {
                log.error("Failed to deduct stock quantity for order item: {}", item);
                throw new InventoryServiceException(ErrorCode.INSUFFICIENT_STOCK);
            }
        });
    }

}
