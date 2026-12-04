package com.ecommerce_microservices.order_service.client.dto;

import lombok.Builder;
import java.math.BigDecimal;

@Builder
public record ProductStockValidationResponse(

    String productId,
    String productName,
    String productThumbnail,
    BigDecimal price,
    Integer stockQuantity,
    Boolean isAvailable

) {}
