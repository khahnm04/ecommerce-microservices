package com.ecommerce_microservices.notification_service.messaging.consumer;

import com.ecommerce_microservices.event.AccountCreatedEvent;
import com.ecommerce_microservices.notification_service.enums.NotificationChannel;
import com.ecommerce_microservices.notification_service.enums.NotificationStatus;
import com.ecommerce_microservices.notification_service.enums.NotificationType;
import com.ecommerce_microservices.notification_service.entity.Notification;
import com.ecommerce_microservices.notification_service.service.MailService;
import com.ecommerce_microservices.notification_service.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.time.Instant;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "ACCOUNT-EVENT-CONSUMER")
public class AccountEventConsumer {

    private final MailService mailService;
    private final NotificationService notificationService;

    @KafkaListener(topics = "account-created", groupId = "notification-service-consumer")
    public void handleAccountCreated(AccountCreatedEvent event) {
        log.info("Received AccountCreatedEvent for email: {}, accountId: {}", event.getEmail(), event.getAccountId());

        mailService.sendEmail(
            event.getEmail(),
            "Chào mừng bạn đến với Aliconcon",
            "welcome",
            Map.of("email", event.getEmail())
        );

        Notification notification = Notification.builder()
            .recipientId(event.getAccountId())
            .channel(NotificationChannel.EMAIL)
            .notificationType(NotificationType.WELCOME_ACCOUNT)
            .title("Chào mừng bạn đến với Aliconcon")
            .content("Tài khoản của bạn đã được kích hoạt thành công. Hãy bắt đầu mua sắm trên Aliconcon ngay hôm nay!")
            .isRead(false)
            .status(NotificationStatus.PENDING)
            .createdAt(Instant.now())
            .sentAt(Instant.now())
            .build();

        notificationService.saveNotification(notification);
    }

}
