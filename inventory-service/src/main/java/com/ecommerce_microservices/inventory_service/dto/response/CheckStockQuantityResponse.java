package com.ecommerce_microservices.inventory_service.dto.response;

import lombok.Builder;
import java.util.UUID;

@Builder
public record CheckStockQuantityResponse(

    UUID productVariantId,
    Integer stockQuantity,
    Boolean isAvailable

) {}
