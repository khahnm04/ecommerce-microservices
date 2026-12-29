package com.ecommerce_microservices.product_service.dto.response;

import com.ecommerce_microservices.product_service.entity.ProductImage;
import com.ecommerce_microservices.product_service.enums.ProductStatus;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Builder
public record ProductPageResponse(

    UUID id,
    String name,
    String slug,
    BigDecimal priceOld,
    BigDecimal priceNew,
    Integer discount,
    Integer soldCount,
    BigDecimal ratingAvg,
    Integer ratingCount,
    String avatar,
    List<ProductImage> images,
    String description,
    String content,
    ProductStatus status,
    Instant createdAt,
    Instant updatedAt,
    Instant deletedAt

) {}
