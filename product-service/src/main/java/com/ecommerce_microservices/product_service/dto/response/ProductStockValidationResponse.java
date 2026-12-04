package com.ecommerce_microservices.product_service.dto.response;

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
