package com.ecommerce_microservices.identity_service.dto.request;

import org.hibernate.validator.constraints.Length;
import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(

    @NotBlank(message = "Phone number is required")
    String phoneNumber,

    @NotBlank(message = "Email is required")
    String email,

    @NotBlank(message = "Password is required")
    @Length(min = 8, message = "Password must be at least 8 characters long")
    String password

) {}
