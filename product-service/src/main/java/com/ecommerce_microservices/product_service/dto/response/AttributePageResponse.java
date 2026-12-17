package com.ecommerce_microservices.product_service.dto.response;

import lombok.Builder;
import java.time.Instant;
import java.util.UUID;

@Builder
public record AttributePageResponse(

    UUID id,
    String code,
    String name,
    String description,
    Instant createdAt,
    Instant updatedAt,
    Instant deletedAt

) {}
