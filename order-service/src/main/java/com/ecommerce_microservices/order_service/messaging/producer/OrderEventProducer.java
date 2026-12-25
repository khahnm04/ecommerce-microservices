package com.ecommerce_microservices.order_service.messaging.producer;

import com.ecommerce_microservices.event.OrderCreatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "ORDER-EVENT-PRODUCER")
public class OrderEventProducer {

    private static final String ORDER_CREATED_TOPIC = "order-created";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendOrderCreated(OrderCreatedEvent event) {
        String orderId = String.valueOf(event.orderId());
        kafkaTemplate.send(ORDER_CREATED_TOPIC, orderId, event)
            .whenComplete((_, exception) -> {
                if (exception != null) {
                    log.error("Failed to send OrderCreatedEvent for orderId: {}", event.orderId(), exception);
                } else {
                    log.info("OrderCreatedEvent sent successfully for orderId: {}", event.orderId());
                }
            });
    }

}
