package com.ecommerce_microservices.product_service.messaging.producer;

import com.ecommerce_microservices.event.ProductVariantCreatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "PRODUCT-EVENT-PRODUCER")
public class ProductEventProducer {

    private static final String PRODUCT_VARIANT_CREATED_TOPIC = "product-variant-created";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendProductVariantCreated(ProductVariantCreatedEvent event) {
        String productId = String.valueOf(event.productId());
        kafkaTemplate.send(PRODUCT_VARIANT_CREATED_TOPIC, productId, event)
            .whenComplete((_, ex) -> {
                if (ex != null) {
                    log.error("Failed to send ProductVariantCreatedEvent for productId: {}", productId, ex);
                } else {
                    log.info("ProductVariantCreatedEvent sent successfully for productId: {}", productId);
                }
            });
    }

}
