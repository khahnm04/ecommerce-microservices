package com.ecommerce_microservices.product_service.dto.response;

import com.ecommerce_microservices.product_service.enums.CategoryStatus;
import lombok.Builder;
import java.time.Instant;
import java.util.UUID;

@Builder
public record UpdateCategoryResponse(

    UUID id,
    UUID parentId,
    String name,
    String slug,
    String icon,
    String avatar,
    String description,
    CategoryStatus status,
    Instant createdAt,
    Instant updatedAt,
    Instant deletedAt

) {}
