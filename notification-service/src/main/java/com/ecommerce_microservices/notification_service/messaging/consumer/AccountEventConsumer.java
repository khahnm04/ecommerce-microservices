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

import static com.ecommerce_microservices.notification_service.constant.EmailSubjectConstant.WELCOME_SUBJECT;
import static com.ecommerce_microservices.notification_service.constant.EmailTemplateConstant.WELCOME_TEMPLATE;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "ACCOUNT-EVENT-CONSUMER")
public class AccountEventConsumer {

    private static final String ACCOUNT_CREATED_TOPIC = "account-created";

    private final MailService mailService;
    private final NotificationService notificationService;

    @KafkaListener(topics = ACCOUNT_CREATED_TOPIC)
    public void handleAccountCreated(AccountCreatedEvent event) {
        log.info("Received AccountCreatedEvent for email: {}, accountId: {}", event.email(), event.accountId());

        mailService.sendEmail(
            event.email(),
            WELCOME_SUBJECT,
            WELCOME_TEMPLATE,
            Map.of("email", event.email())
        );

        Notification notification = Notification.builder()
            .recipientId(event.accountId())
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
