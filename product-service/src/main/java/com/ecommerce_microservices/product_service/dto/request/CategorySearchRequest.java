package com.ecommerce_microservices.product_service.dto.request;

import com.ecommerce_microservices.product_service.enums.CategoryStatus;
import java.time.Instant;

public record CategorySearchRequest(

    String keyword,
    Boolean isDeleted,
    Instant startDate,
    Instant endDate,
    CategoryStatus status

) {}
