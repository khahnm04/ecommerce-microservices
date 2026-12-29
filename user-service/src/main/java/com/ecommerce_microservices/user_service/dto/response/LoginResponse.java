package com.ecommerce_microservices.user_service.dto.response;

import lombok.Builder;
import java.util.Set;
import java.util.UUID;

@Builder
public record LoginResponse(

    UUID accountId,
    String accessToken,
    String refreshToken,
    Set<String> roles

) {}
