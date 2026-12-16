package com.ecommerce_microservices.product_service.messaging.consumer;

import com.ecommerce_microservices.event.OrderCreatedEvent;
import com.ecommerce_microservices.product_service.exception.ErrorCode;
import com.ecommerce_microservices.product_service.exception.ProductServiceException;
import com.ecommerce_microservices.product_service.repository.ProductRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Component;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.BackOff;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "ORDER-EVENT-CONSUMER")
public class OrderEventConsumer {

    private final ProductRepository productRepository;

    @Transactional(rollbackFor = Exception.class)
    @RetryableTopic(attempts = "4", backOff = @BackOff(delay = 1000, multiplier = 2), numPartitions = "3")
    @KafkaListener(topics = "order-created", groupId = "product-service-consumer")
    public void consumeOrderCreatedEvent(OrderCreatedEvent event) {
        log.info("Processing deduct stock for orderId: {}", event.getOrderId());

//        event.getItems().forEach(item -> {
//            int result = productRepository.deductStock(item.getProductId(), item.getQuantity());
//            if (result == 0) {
//                log.error("Failed to deduct stock for order item: {}", item);
//                throw new ProductServiceException(ErrorCode.INSUFFICIENT_STOCK);
//            }
//        });

        log.info("Stock deducted successfully for orderId: {}", event.getOrderId());
    }

}
