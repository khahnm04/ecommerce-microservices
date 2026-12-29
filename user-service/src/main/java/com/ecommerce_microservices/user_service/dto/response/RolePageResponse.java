package com.ecommerce_microservices.user_service.dto.response;

import lombok.Builder;
import java.time.Instant;
import java.util.UUID;

@Builder
public record RolePageResponse(

    UUID id,
    String code,
    String name,
    String description,
    Instant createdAt,
    Instant updatedAt,
    Instant deletedAt

) {}
