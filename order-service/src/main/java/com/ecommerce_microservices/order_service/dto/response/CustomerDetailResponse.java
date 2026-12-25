package com.ecommerce_microservices.order_service.dto.response;

import lombok.Builder;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Builder(toBuilder = true)
public record CustomerDetailResponse(

    UUID id,
    UUID accountId,
    String email,
    String phoneNumber,
    String fullName,
    LocalDate dateOfBirth,
    String avatar,
    String gender,
    String status,
    Instant createdAt,
    Instant updatedAt,
    Instant deletedAt

) {}
