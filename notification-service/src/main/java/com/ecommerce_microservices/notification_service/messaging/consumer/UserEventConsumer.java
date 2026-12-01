package com.ecommerce_microservices.notification_service.messaging.consumer;

import com.ecommerce_microservices.event.UserCreatedEvent;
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
@Slf4j(topic = "USER-EVENT-CONSUMER")
public class UserEventConsumer {

    private final MailService mailService;
    private final NotificationService notificationService;

    @KafkaListener(topics = "user-created", groupId = "notification-service-consumer")
    public void handleUserCreated(UserCreatedEvent event) {
        log.info("Received UserCreatedEvent for email: {}, userId: {}", event.getEmail(), event.getUserId());

        mailService.sendEmail(
            event.getEmail(),
            "Chào mừng bạn đến với Aliconcon",
            "welcome",
            Map.of("email", event.getEmail())
        );

        Notification notification = Notification.builder()
            .recipientId(event.getUserId())
            .channel(NotificationChannel.EMAIL)
            .notificationType(NotificationType.WELCOME_USER)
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
