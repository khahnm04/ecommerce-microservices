package com.ecommerce_microservices.identity_service.dto.response;

import lombok.Builder;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Builder(toBuilder = true)
public record RoleDetailResponse(

    UUID id,
    String code,
    String name,
    String description,
    List<PermissionResponse> permissions,
    Instant createdAt,
    Instant updatedAt,
    Instant deletedAt

) {}
