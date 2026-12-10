package com.ecommerce_microservices.identity_service.dto.request;

import com.ecommerce_microservices.identity_service.enums.AccountStatus;
import com.ecommerce_microservices.identity_service.enums.GenderType;
import lombok.Builder;
import java.time.LocalDate;
import java.util.UUID;

@Builder(toBuilder = true)
public record CreateAdminRequest(

    UUID accountId,
    String email,
    String phoneNumber,
    String fullName,
    LocalDate dateOfBirth,
    String avatar,
    GenderType gender,
    AccountStatus status

) {}
