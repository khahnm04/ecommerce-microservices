package com.ecommerce_microservices.identity_service.dto.response;

import com.ecommerce_microservices.identity_service.enums.AccountStatus;
import com.ecommerce_microservices.identity_service.enums.GenderType;
import java.time.LocalDate;
import java.util.UUID;

public record CreateAdminResponse(

    UUID id,
    UUID accountId,
    String email,
    String phoneNumber,
    String fullName,
    LocalDate dateOfBirth,
    String avatar,
    GenderType gender,
    AccountStatus status

) {}
