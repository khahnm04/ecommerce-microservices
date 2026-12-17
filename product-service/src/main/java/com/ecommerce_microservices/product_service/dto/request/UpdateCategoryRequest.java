package com.ecommerce_microservices.product_service.dto.request;

import com.ecommerce_microservices.product_service.enums.CategoryStatus;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public record UpdateCategoryRequest(

    UUID parentId,

    @NotBlank(message = "Name is required")
    String name,

    @NotBlank(message = "Slug is required")
    String slug,

    String icon,
    String avatar,
    String description,
    CategoryStatus status

) {}
