package com.ecommerce_microservices.notification_service.service;

import com.ecommerce_microservices.notification_service.entity.Notification;
import com.ecommerce_microservices.notification_service.dto.request.MarkReadRequest;
import com.ecommerce_microservices.notification_service.dto.response.NotificationResponse;
import com.ecommerce_microservices.notification_service.dto.response.SliceResponse;
import java.util.UUID;

public interface NotificationService {

    void saveNotification(Notification notification);

    SliceResponse<NotificationResponse> myNotification(UUID recipientId, int page, int size);

    Long markNotificationsAsRead(MarkReadRequest request);

    Long markAllAsRead(UUID recipientId);

}
