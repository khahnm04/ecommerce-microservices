package com.ecommerce_microservices.api_gateway.dto.response;

import lombok.Builder;

@Builder
public record ErrorResponse(

    int code,
    String message,
    String error,
    String path,
    long timestamp

) {}
