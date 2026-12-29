package com.ecommerce_microservices.user_service.dto.request;

import com.ecommerce_microservices.user_service.enums.PrincipalType;
import org.hibernate.validator.constraints.Length;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Email;

public record LoginRequest(

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email address")
    String email,

    @NotBlank(message = "Password is required")
    @Length(min = 8, message = "Password must be at least 8 characters long")
    String password,

    @NotNull(message = "Principal type is required")
    PrincipalType principalType

) {}
