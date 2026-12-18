package com.ecommerce_microservices.product_service.dto.response;

import com.ecommerce_microservices.product_service.enums.ProductStatus;
import com.ecommerce_microservices.product_service.entity.ProductImage;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Builder(toBuilder = true)
public record ProductDetailResponse(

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
    Set<AttributeItem> attributes,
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
        Integer stock,
        Boolean status,
        Set<AttributeValueItem> attributeValues
    ) {
        @Builder
        public record AttributeValueItem(
            UUID id,
            String attributeName,
            String attributeCode,
            String label,
            String value
        ) {}
    }

    @Builder
    public record AttributeItem(
        UUID id,
        String name,
        String code,
        String description,
        Set<AttributeValueItem> attributeValues
    ) {
        @Builder
        public record AttributeValueItem(
            UUID id,
            String label,
            String value
        ) {}
    }

}
