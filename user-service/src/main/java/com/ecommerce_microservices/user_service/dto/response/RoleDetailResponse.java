package com.ecommerce_microservices.user_service.dto.response;

import lombok.Builder;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Builder
public record RoleDetailResponse(

    UUID id,
    String code,
    String name,
    String description,
    List<PermissionItem> permissions,
    Instant createdAt,
    Instant updatedAt,
    Instant deletedAt

) {

    @Builder
    public record PermissionItem(
        UUID id,
        String code,
        String name,
        String module
    ) {}

}
