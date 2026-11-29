package com.ecommerce_microservices.search_service.dto.response;

import lombok.Builder;

@Builder
public record CategoryCount(

    String name,
    long count

) {}
