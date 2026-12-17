package com.ecommerce_microservices.product_service.dto.response;

import lombok.Builder;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Builder
public record UpdateAttributeResponse(

    UUID id,
    String code,
    String name,
    String description,
    Set<UpdateAttributeValueResponse> attributeValues,
    Instant createdAt,
    Instant updatedAt,
    Instant deletedAt

) {

    @Builder
    public record UpdateAttributeValueResponse(

        UUID id,
        String value,
        String label

    ) {}

}
