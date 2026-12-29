package com.ecommerce_microservices.notification_service.service.impl;

import com.ecommerce_microservices.notification_service.service.MailService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.TemplateEngine;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "MAIL-SERVICE")
public class MailServiceImpl implements MailService {

    @Value("${spring.mail.username}")
    private String from;

    private final JavaMailSender javaMailSender;
    private final TemplateEngine emailTemplateEngine;

    @Override
    public void sendEmail(String to, String subject, String templateName, Map<String, Object> params) {
        MimeMessage message = javaMailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, StandardCharsets.UTF_8.name());
            helper.setFrom(from, "Aliconcon");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setSentDate(new Date());

            Context context = new Context();
            context.setVariables(params);

            String htmlContent = emailTemplateEngine.process(templateName, context);
            helper.setText(htmlContent, true);

            javaMailSender.send(message);
            log.info("Send email successfully to: {}", to);
        } catch (MessagingException | UnsupportedEncodingException exception) {
            log.error("Failed to send email to: {}. Error: {}", to, exception.getMessage());
        }
    }

}
