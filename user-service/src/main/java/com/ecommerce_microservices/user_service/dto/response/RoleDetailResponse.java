package com.ecommerce_microservices.user_service.dto.response;

import lombok.Builder;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Builder(toBuilder = true)
public record RoleDetailResponse(

    UUID id,
    String code,
    String name,
    String description,
    Set<PermissionResponse> permissions,
    Instant createdAt,
    Instant updatedAt,
    Instant deletedAt

) {}
