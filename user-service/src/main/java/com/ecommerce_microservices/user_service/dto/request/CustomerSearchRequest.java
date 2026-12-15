package com.ecommerce_microservices.user_service.dto.request;

import com.ecommerce_microservices.user_service.enums.AccountStatus;
import java.time.Instant;

public record CustomerSearchRequest(

    String keyword,
    Boolean isDeleted,
    Instant startDate,
    Instant endDate,
    AccountStatus status

) {}
