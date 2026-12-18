package com.ecommerce_microservices.product_service.dto.response;

import com.ecommerce_microservices.product_service.entity.ProductImage;
import com.ecommerce_microservices.product_service.enums.ProductStatus;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Builder(toBuilder = true)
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
    Set<ProductImage> images,
    String description,
    String content,
    ProductStatus status,
    Instant createdAt,
    Instant updatedAt,
    Instant deletedAt

) {}
