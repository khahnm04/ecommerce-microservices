package com.ecommerce_microservices.notification_service.service.impl;

import com.ecommerce_microservices.notification_service.enums.NotificationStatus;
import com.ecommerce_microservices.notification_service.entity.Notification;
import com.ecommerce_microservices.notification_service.service.NotificationService;
import com.ecommerce_microservices.notification_service.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "NOTIFICATION-SERVICE")
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    @Override
    public void saveNotification(Notification notification) {
        try {
            notification.setStatus(NotificationStatus.SENT);
            notificationRepository.save(notification);
            log.info("Notification saved successfully: {}", notification);
        } catch (Exception e) {
            log.error("Failed to save notification: {}", notification, e);
            notification.setStatus(NotificationStatus.FAILED);
            notificationRepository.save(notification);
        }
    }

}
