package com.ecommerce_microservices.product_service.dto.request;

import com.ecommerce_microservices.product_service.enums.ProductStatus;
import com.ecommerce_microservices.product_service.entity.ProductImage;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record UpdateProductRequest(

    @NotBlank(message = "Name is required")
    String name,

    @NotBlank(message = "Slug is required")
    String slug,

    @NotBlank(message = "Avatar is required")
    String avatar,

    @NotEmpty(message = "Images are required")
    List<ProductImage> images,

    String description,
    String content,
    ProductStatus status,

    @NotEmpty(message = "Categories are required")
    Set<UUID> categories,

    @NotEmpty(message = "Product variants are required")
    List<@Valid ProductVariantItem> productVariants

) {

    public record ProductVariantItem(
        UUID id,

        @NotBlank(message = "Sku is required")
        String sku,

        @NotBlank(message = "Avatar is required")
        String avatar,

        @NotNull(message = "Price old is required")
        @DecimalMin(value = "0.0", message = "Price old must be greater than or equal to 0.0")
        BigDecimal priceOld,

        @NotNull(message = "Price new is required")
        @DecimalMin(value = "0.0", message = "Price new must be greater than or equal to 0.0")
        BigDecimal priceNew,

        @NotNull(message = "Stock is required")
        @Min(value = 0, message = "Stock quantity must be greater than or equal to 0")
        Integer stockQuantity,

        @NotNull(message = "Status is required")
        Boolean status,

        @NotEmpty(message = "Attribute values are required")
        Set<UUID> attributeValues
    ) {}

}
