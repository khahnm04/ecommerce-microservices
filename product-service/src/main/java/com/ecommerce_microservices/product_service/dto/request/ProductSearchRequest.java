package com.ecommerce_microservices.product_service.dto.request;

import com.ecommerce_microservices.product_service.enums.ProductStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProductSearchRequest(

    String keyword,
    Boolean isDeleted,
    Instant startDate,
    Instant endDate,
    ProductStatus status,
    UUID categoryId,
    BigDecimal minPrice,
    BigDecimal maxPrice,
    Boolean inStock

) {}
