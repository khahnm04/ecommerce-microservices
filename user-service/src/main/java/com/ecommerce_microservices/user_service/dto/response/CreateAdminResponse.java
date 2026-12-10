package com.ecommerce_microservices.user_service.dto.response;

import com.ecommerce_microservices.user_service.enums.GenderType;
import com.ecommerce_microservices.user_service.enums.AccountStatus;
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
