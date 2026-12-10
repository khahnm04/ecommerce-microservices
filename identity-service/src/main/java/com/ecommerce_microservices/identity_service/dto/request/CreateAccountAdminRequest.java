package com.ecommerce_microservices.identity_service.dto.request;

import com.ecommerce_microservices.identity_service.enums.GenderType;
import com.ecommerce_microservices.identity_service.enums.AccountStatus;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

public record CreateAccountAdminRequest(

    String email,
    String phoneNumber,
    String password,
    String fullName,
    LocalDate dateOfBirth,
    String avatar,
    GenderType gender,
    AccountStatus status,
    Set<UUID> roles

) {}
