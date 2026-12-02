package com.ecommerce_microservices.notification_service.dto.response;

import com.ecommerce_microservices.notification_service.enums.NotificationChannel;
import com.ecommerce_microservices.notification_service.enums.NotificationType;
import lombok.*;
import java.time.Instant;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {

    private String id;
    private String recipientId;
    private NotificationChannel channel;
    private NotificationType notificationType;
    private String title;
    private String content;
    private Map<String, Object> metadata;
    private Boolean isRead;
    private Instant createdAt;
    private Instant sentAt;

}
