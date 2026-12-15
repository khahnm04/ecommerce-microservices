package com.ecommerce_microservices.user_service.dto.request;

import com.ecommerce_microservices.user_service.enums.GenderType;
import com.ecommerce_microservices.user_service.enums.AccountStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

public record CreateAdminRequest(

    @NotBlank(message = "Email is required")
    String email,

    @NotBlank(message = "Phone number is required")
    String phoneNumber,

    @NotBlank(message = "Password is required")
    String password,

    @NotBlank(message = "Full name is required")
    String fullName,

    LocalDate dateOfBirth,
    String avatar,
    GenderType gender,
    AccountStatus status,

    @NotEmpty(message = "Roles is required")
    Set<UUID> roles

) {}
