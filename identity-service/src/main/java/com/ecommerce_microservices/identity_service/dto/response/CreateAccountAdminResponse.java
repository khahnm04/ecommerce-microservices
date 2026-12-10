package com.ecommerce_microservices.identity_service.dto.response;

import com.ecommerce_microservices.identity_service.enums.GenderType;
import com.ecommerce_microservices.identity_service.enums.AccountStatus;
import lombok.Builder;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

@Builder(toBuilder = true)
public record CreateAccountAdminResponse(

    UUID id,
    UUID accountId,
    String email,
    String phoneNumber,
    String fullName,
    LocalDate dateOfBirth,
    String avatar,
    GenderType gender,
    AccountStatus status,
    Set<String> roles,
    Instant createdAt,
    Instant updatedAt,
    Instant deletedAt

) {}
