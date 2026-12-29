package com.ecommerce_microservices.notification_service.controller;

import com.ecommerce_microservices.notification_service.dto.request.MarkReadRequest;
import com.ecommerce_microservices.notification_service.dto.response.ApiResponse;
import com.ecommerce_microservices.notification_service.dto.response.SliceResponse;
import com.ecommerce_microservices.notification_service.dto.response.NotificationResponse;
import com.ecommerce_microservices.notification_service.service.NotificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.HttpStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.Objects;
import java.util.UUID;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    ApiResponse<SliceResponse<NotificationResponse>> getMyNotification(
        @AuthenticationPrincipal Jwt jwt,
        @RequestParam(name = "page", defaultValue = "1") @Min(1) int page,
        @RequestParam(name = "size", defaultValue = "10") @Min(1) @Max(100) int size
    ) {
        log.info("JWT sub = {}", jwt.getSubject());
        UUID recipientId = UUID.fromString(Objects.requireNonNull(jwt.getSubject()));
        var data = notificationService.myNotification(recipientId, page, size);
        return ApiResponse.<SliceResponse<NotificationResponse>>builder()
            .code(HttpStatus.OK.value())
            .message("Notifications retrieved successfully")
            .data(data)
            .build();
    }

    @PutMapping("/mark-as-read")
    public ApiResponse<Long> markAsRead(
        @Valid @RequestBody MarkReadRequest request
    ) {
        var data = notificationService.markNotificationsAsRead(request);
        return ApiResponse.<Long>builder()
            .code(HttpStatus.OK.value())
            .message("Notifications marked as read successfully")
            .data(data)
            .build();
    }

    @PutMapping("/mark-all-as-read")
    public ApiResponse<Long> markAllAsRead(
        @AuthenticationPrincipal Jwt jwt
    ) {
        UUID recipientId = UUID.fromString(Objects.requireNonNull(jwt.getSubject()));
        var data = notificationService.markAllAsRead(recipientId);
        return ApiResponse.<Long>builder()
            .code(HttpStatus.OK.value())
            .message("All notifications marked as read successfully")
            .data(data)
            .build();
    }

}
