package com.ecommerce_microservices.inventory_service.messaging.consumer;

import com.ecommerce_microservices.event.OrderCreatedEvent;
import com.ecommerce_microservices.inventory_service.dto.request.DeductStockQuantityRequest;
import com.ecommerce_microservices.inventory_service.service.InventoryService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "ORDER-EVENT-CONSUMER")
public class OrderEventConsumer {

    private final InventoryService inventoryService;

    private static final String ORDER_CREATED_TOPIC = "order-created";

    @KafkaListener(topics = ORDER_CREATED_TOPIC)
    public void handleOrderCreatedEvent(OrderCreatedEvent event) {
        log.info("Received OrderCreatedEvent for orderId: {}", event.orderId());

        DeductStockQuantityRequest request = DeductStockQuantityRequest.builder()
            .items(event.items().stream()
                .map(item -> DeductStockQuantityRequest.OrderItem.builder()
                    .productVariantId(item.productVariantId())
                    .quantity(item.quantity())
                    .build()
                )
                .toList())
            .build();

        inventoryService.deductStockQuantity(request);
        log.info("Stock deducted successfully for orderId: {}", event.orderId());
    }

}
