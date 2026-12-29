package com.ecommerce_microservices.product_service.messaging.producer;

import com.ecommerce_microservices.event.ProductVariantCreatedEvent;
import com.ecommerce_microservices.event.ProductVariantUpdatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "PRODUCT-EVENT-PRODUCER")
public class ProductEventProducer {

    private static final String PRODUCT_VARIANT_CREATED_TOPIC = "product-variant-created";
    private static final String PRODUCT_VARIANT_UPDATED_TOPIC = "product-variant-updated";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendProductVariantCreated(ProductVariantCreatedEvent event) {
        String productId = String.valueOf(event.productId());
        kafkaTemplate.send(PRODUCT_VARIANT_CREATED_TOPIC, productId, event)
            .whenComplete((_, exception) -> {
                if (exception != null) {
                    log.error("Failed to send ProductVariantCreatedEvent for productId: {}", productId, exception);
                } else {
                    log.info("ProductVariantCreatedEvent sent successfully for productId: {}", productId);
                }
            });
    }

    public void sendProductVariantUpdated(ProductVariantUpdatedEvent event) {
        String productId = String.valueOf(event.productId());
        kafkaTemplate.send(PRODUCT_VARIANT_UPDATED_TOPIC, productId, event)
            .whenComplete((_, exception) -> {
                if (exception != null) {
                    log.error("Failed to send ProductVariantUpdatedEvent for productId: {}", productId, exception);
                } else {
                    log.info("ProductVariantUpdatedEvent sent successfully for productId: {}", productId);
                }
            });
    }

}
