package com.ecommerce_microservices.notification_service.repository;

import com.ecommerce_microservices.notification_service.entity.Notification;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends MongoRepository<Notification, String> {

    Slice<Notification> findByRecipientId(UUID recipientId, Pageable pageable);

    @Query("{ '_id': { $in: ?0 } }")
    @Update("{ '$set': { 'isRead': true } }")
    long markAsReadByIds(List<String> ids);

    @Query("{ 'recipientId': ?0, 'isRead': false }")
    @Update("{ '$set': { 'isRead': true } }")
    long markAllAsReadByRecipientId(UUID recipientId);

}
