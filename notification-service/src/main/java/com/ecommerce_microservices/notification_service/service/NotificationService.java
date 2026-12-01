package com.ecommerce_microservices.notification_service.service;

import com.ecommerce_microservices.notification_service.entity.Notification;

public interface NotificationService {

    void saveNotification(Notification notification);

}
