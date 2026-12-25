package com.ecommerce_microservices.product_service.dto.response;

import com.ecommerce_microservices.product_service.entity.ProductImage;
import com.ecommerce_microservices.product_service.enums.ProductStatus;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Builder(toBuilder = true)
public record UpdateProductResponse(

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
    Set<CategoryItem> categories,
    Set<ProductVariantItem> variants,
    Instant createdAt,
    Instant updatedAt,
    Instant deletedAt

) {

    @Builder
    public record CategoryItem(
        UUID id,
        String name,
        String slug
    ) {}

    @Builder
    public record ProductVariantItem(
        UUID id,
        String sku,
        String avatar,
        BigDecimal priceOld,
        BigDecimal priceNew,
        Integer stockQuantity,
        Boolean status,
        Set<AttributeValueItem> attributeValues
    ) {}

    @Builder
    public record AttributeValueItem(
        UUID id,
        String attributeName,
        String attributeCode,
        String label,
        String value
    ) {}

}
