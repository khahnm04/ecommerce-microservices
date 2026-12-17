package com.ecommerce_microservices.product_service.dto.request;

import java.time.Instant;

public record AttributeSearchRequest(

    String keyword,
    Boolean isDeleted,
    Instant startDate,
    Instant endDate

) {}
