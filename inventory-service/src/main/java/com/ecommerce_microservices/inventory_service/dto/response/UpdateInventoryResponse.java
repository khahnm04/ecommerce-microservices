package com.ecommerce_microservices.inventory_service.dto.response;

import java.time.Instant;
import java.util.UUID;

public record UpdateInventoryResponse(

    UUID id,
    UUID productVariantId,
    int stockQuantity,
    Instant createdAt,
    Instant updatedAt

) {}
