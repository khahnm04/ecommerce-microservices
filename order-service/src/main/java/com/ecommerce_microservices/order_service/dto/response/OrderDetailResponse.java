package com.ecommerce_microservices.order_service.dto.response;

import lombok.Builder;
import java.math.BigDecimal;

@Builder
public record OrderDetailResponse(

    String id,
    String productId,
    String productName,
    String productThumbnail,
    BigDecimal price,
    Integer quantity

) {}
