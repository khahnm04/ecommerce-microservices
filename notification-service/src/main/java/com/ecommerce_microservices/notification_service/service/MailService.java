package com.ecommerce_microservices.notification_service.service;

import java.util.Map;

public interface MailService {

    void sendEmail(String to, String subject, String templateName, Map<String, Object> params);

}
