package com.ecommerce_microservices.notification_service.dto.response;

import com.ecommerce_microservices.notification_service.enums.NotificationChannel;
import com.ecommerce_microservices.notification_service.enums.NotificationType;
import lombok.Builder;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Builder
public record NotificationResponse(

    String id,
    UUID recipientId,
    NotificationChannel channel,
    NotificationType notificationType,
    String title,
    String content,
    Map<String, Object> metadata,
    Boolean isRead,
    Instant createdAt,
    Instant sentAt

) {}
