package com.ecommerce_microservices.notification_service.mapper;

import com.ecommerce_microservices.notification_service.dto.response.NotificationResponse;
import com.ecommerce_microservices.notification_service.entity.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public NotificationResponse toNotificationResponse(Notification notification) {
        return NotificationResponse.builder()
            .id(notification.getId())
            .recipientId(notification.getRecipientId())
            .channel(notification.getChannel())
            .notificationType(notification.getNotificationType())
            .title(notification.getTitle())
            .content(notification.getContent())
            .metadata(notification.getMetadata())
            .isRead(notification.isRead())
            .createdAt(notification.getCreatedAt())
            .sentAt(notification.getSentAt())
            .build();
    }

}
