package com.ecommerce_microservices.identity_service.messaging.producer;

import com.ecommerce_microservices.event.AccountCreatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "USER-EVENT-PRODUCER")
public class AccountEventProducer {

    private static final String USER_CREATED_TOPIC = "user-created";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void send(AccountCreatedEvent event) {
        String accountId = String.valueOf(event.getAccountId());
        kafkaTemplate.send(USER_CREATED_TOPIC, accountId, event)
            .whenComplete((_, ex) -> {
                if (ex != null) {
                    log.error("Failed to send AccountCreatedEvent for accountId: {}", accountId, ex);
                } else {
                    log.info("AccountCreatedEvent sent successfully for accountId: {}", accountId);
                }
            });
    }

}
