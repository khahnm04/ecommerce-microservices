package com.ecommerce_microservices.inventory_service.dto.response;

import lombok.Builder;

@Builder
public record ErrorResponse(

    int code,
    String message,
    String error,
    String path,
    long timestamp

) {}
