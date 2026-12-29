package com.ecommerce_microservices.inventory_service.messaging.consumer;

import com.ecommerce_microservices.event.ProductVariantCreatedEvent;
import com.ecommerce_microservices.event.ProductVariantUpdatedEvent;
import com.ecommerce_microservices.inventory_service.dto.request.CreateInventoryRequest;
import com.ecommerce_microservices.inventory_service.dto.request.UpdateInventoryRequest;
import com.ecommerce_microservices.inventory_service.service.InventoryService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "PRODUCT-EVENT-CONSUMER")
public class ProductEventConsumer {

    private static final String PRODUCT_VARIANT_CREATED_TOPIC = "product-variant-created";
    private static final String PRODUCT_VARIANT_UPDATED_TOPIC = "product-variant-updated";

    private final InventoryService inventoryService;

    @KafkaListener(topics = PRODUCT_VARIANT_CREATED_TOPIC)
    public void handleProductVariantCreated(ProductVariantCreatedEvent event) {
        log.info("Received ProductVariantCreatedEvent for productId: {}", event.productId());

        CreateInventoryRequest request = CreateInventoryRequest.builder()
            .items(event.items().stream()
                .map(item -> CreateInventoryRequest.InventoryItem.builder()
                    .productVariantId(item.productVariantId())
                    .stockQuantity(item.stockQuantity())
                    .build())
                .toList())
            .build();

        var response = inventoryService.createInventory(request);
        log.info("Created {} inventories for productId: {}", response.size(), event.productId());
    }

    @KafkaListener(topics = PRODUCT_VARIANT_UPDATED_TOPIC)
    public void handleProductVariantUpdated(ProductVariantUpdatedEvent event) {
        log.info("Received ProductVariantUpdatedEvent for productId: {}", event.productId());

        UpdateInventoryRequest request = UpdateInventoryRequest.builder()
            .items(event.items().stream()
                .map(item -> UpdateInventoryRequest.InventoryItem.builder()
                    .productVariantId(item.productVariantId())
                    .stockQuantity(item.stockQuantity())
                    .build())
                .toList())
            .build();

        var response = inventoryService.updateInventory(request);
        log.info("Updated {} inventories for productId: {}", response.size(), event.productId());
    }

}
