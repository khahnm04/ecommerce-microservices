package com.ecommerce_microservices.user_service.dto.request;

import com.ecommerce_microservices.user_service.enums.AccountStatus;
import com.ecommerce_microservices.user_service.enums.GenderType;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record CreateCustomerRequest(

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
    AccountStatus status

) {}
