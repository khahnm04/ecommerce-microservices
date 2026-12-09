package com.ecommerce_microservices.notification_service.entity;

import com.ecommerce_microservices.notification_service.enums.NotificationChannel;
import com.ecommerce_microservices.notification_service.enums.NotificationStatus;
import com.ecommerce_microservices.notification_service.enums.NotificationType;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "notifications")
public class Notification {

    @MongoId
    private String id;

    private UUID accountId;

    private UUID recipientId;

    private NotificationChannel channel;

    private NotificationType notificationType;

    private String title;

    private String content;

    private Map<String, Object> metadata;

    @Builder.Default
    private boolean isRead = false;

    private NotificationStatus status;

    private Instant createdAt;

    private Instant sentAt;

}
