package com.ecommerce_microservices.user_service.dto.response;

import com.ecommerce_microservices.user_service.enums.AccountStatus;
import com.ecommerce_microservices.user_service.enums.GenderType;
import lombok.Builder;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Builder(toBuilder = true)
public record UpdateCustomerResponse(

    UUID id,
    UUID accountId,
    String email,
    String phoneNumber,
    String fullName,
    LocalDate dateOfBirth,
    String avatar,
    GenderType gender,
    AccountStatus status,
    Instant createdAt,
    Instant updatedAt,
    Instant deletedAt

) {}
