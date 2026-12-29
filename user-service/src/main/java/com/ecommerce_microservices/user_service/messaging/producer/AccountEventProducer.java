package com.ecommerce_microservices.user_service.messaging.producer;

import com.ecommerce_microservices.event.AccountCreatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "ACCOUNT-EVENT-PRODUCER")
public class AccountEventProducer {

    private static final String ACCOUNT_CREATED_TOPIC = "account-created";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendAccountCreated(AccountCreatedEvent event) {
        String accountId = String.valueOf(event.accountId());
        kafkaTemplate.send(ACCOUNT_CREATED_TOPIC, accountId, event)
            .whenComplete((_, exception) -> {
                if (exception != null) {
                    log.error("Failed to send AccountCreatedEvent for accountId: {}", accountId, exception);
                } else {
                    log.info("AccountCreatedEvent sent successfully for accountId: {}", accountId);
                }
            });
    }

}
