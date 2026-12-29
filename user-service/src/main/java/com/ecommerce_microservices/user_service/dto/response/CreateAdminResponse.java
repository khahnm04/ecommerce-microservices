package com.ecommerce_microservices.user_service.dto.response;

import com.ecommerce_microservices.user_service.enums.GenderType;
import com.ecommerce_microservices.user_service.enums.AccountStatus;
import lombok.Builder;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Builder
public record CreateAdminResponse(

    UUID id,
    UUID accountId,
    String email,
    String phone,
    String fullName,
    LocalDate dateOfBirth,
    String avatar,
    GenderType gender,
    AccountStatus status,
    List<String> roles,
    Instant createdAt,
    Instant updatedAt,
    Instant deletedAt

) {}
