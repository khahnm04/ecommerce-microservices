package com.ecommerce_microservices.user_service.dto.response;

import lombok.Builder;

@Builder
public record RefreshTokenResponse(

    String accessToken,
    String refreshToken

) {}
