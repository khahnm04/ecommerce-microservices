package com.ecommerce_microservices.identity_service.dto.response;

import lombok.Builder;
import java.time.Instant;
import java.util.UUID;

@Builder(toBuilder = true)
public record RolePageResponse(

    UUID id,
    String code,
    String name,
    String description,
    Instant createdAt,
    Instant updatedAt,
    Instant deletedAt

) {}
