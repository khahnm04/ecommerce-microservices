package com.ecommerce_microservices.product_service.dto.response;

import lombok.Builder;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Builder
public record AttributeDetailResponse(

    UUID id,
    String code,
    String name,
    String description,
    List<AttributeValueItem> attributeValues,
    Instant createdAt,
    Instant updatedAt,
    Instant deletedAt

) {

    @Builder
    public record AttributeValueItem(
        UUID id,
        String label,
        String value
    ) {}

}
