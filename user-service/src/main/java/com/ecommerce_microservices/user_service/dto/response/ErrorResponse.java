package com.ecommerce_microservices.user_service.dto.response;

import lombok.Builder;

@Builder
public record ErrorResponse(

    int code,
    String message,
    String error,
    String path,
    long timestamp

) {}
