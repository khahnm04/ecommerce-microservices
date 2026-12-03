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
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    ApiResponse<SliceResponse<NotificationResponse>> getMyNotification(
        @AuthenticationPrincipal Jwt jwt,
        @RequestParam(name = "page", defaultValue = "1") int page,
        @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        var data = notificationService.myNotification(jwt.getSubject(), page, size);
        return ApiResponse.<SliceResponse<NotificationResponse>>builder()
            .code(HttpStatus.OK.value())
            .message("Notifications retrieved successfully")
            .data(data)
            .build();
    }

    @PutMapping("/mark-as-read")
    public ApiResponse<Long> markAsRead(
        @RequestBody @Valid MarkReadRequest request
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
        var userId = jwt.getSubject();
        var data = notificationService.markAllAsRead(userId);
        return ApiResponse.<Long>builder()
            .code(HttpStatus.OK.value())
            .message("All notifications marked as read successfully")
            .data(data)
            .build();
    }

}
