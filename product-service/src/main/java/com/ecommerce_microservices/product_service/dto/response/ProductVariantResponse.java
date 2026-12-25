package com.ecommerce_microservices.product_service.dto.response;

import lombok.Builder;
import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record ProductVariantResponse(

    UUID productId,
    UUID productVariantId,
    String productVariantName,
    String productVariantAvatar,
    String productVariantSku,
    BigDecimal price,
    int quantity

) {}
