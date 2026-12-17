package com.ecommerce_microservices.product_service.dto.response;

import com.ecommerce_microservices.product_service.enums.CategoryStatus;
import java.time.Instant;
import java.util.UUID;
import lombok.Builder;

@Builder
public record CreateCategoryResponse(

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
