package com.ecommerce_microservices.user_service.dto.request;

import java.time.Instant;

public record RoleSearchRequest(

    String keyword,
    Boolean isDeleted,
    Instant startDate,
    Instant endDate

) {}
