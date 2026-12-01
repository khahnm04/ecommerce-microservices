package com.ecommerce_microservices.notification_service.messaging.consumer;

import com.ecommerce_microservices.event.UserCreatedEvent;
import com.ecommerce_microservices.notification_service.service.MailService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "USER-EVENT-CONSUMER")
public class UserEventConsumer {

    private final MailService mailService;

    @KafkaListener(topics = "user-created", groupId = "notification-service-consumer")
    public void handleUserCreated(UserCreatedEvent event) {
        log.info("Received user-created event for email: {}", event.getEmail());

        mailService.sendEmail(
            event.getEmail(),
            "Chào mừng bạn đến với Aliconcon",
            "welcome",
            Map.of("email", event.getEmail())
        );
    }

}
