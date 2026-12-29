package com.ecommerce_microservices.user_service.dto.response;

import lombok.Builder;

@Builder
public record UpdateAvatarAdminResponse(

    String avatarKey,
    String avatarUrl

) {}
