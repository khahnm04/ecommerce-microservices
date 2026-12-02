package com.ecommerce_microservices.notification_service.repository;

import com.ecommerce_microservices.notification_service.entity.Notification;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

@Repository
public interface NotificationRepository extends MongoRepository<Notification, String> {

    Slice<Notification> findByRecipientId(String recipientId, Pageable pageable);

}
