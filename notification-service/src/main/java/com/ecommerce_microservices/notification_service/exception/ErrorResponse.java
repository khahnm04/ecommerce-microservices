package com.ecommerce_microservices.notification_service.exception;

import lombok.Builder;

@Builder
public record ErrorResponse(

    int code,
    String message,
    String error,
    String path,
    long timestamp

) {}
