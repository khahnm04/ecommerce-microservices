package com.ecommerce_microservices.search_service.dto.response;

import lombok.Builder;

@Builder
public record PriceRangeBucket(

    String range,
    long count

) {}
