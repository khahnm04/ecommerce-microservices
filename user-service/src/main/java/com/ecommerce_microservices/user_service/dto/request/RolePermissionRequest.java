package com.ecommerce_microservices.user_service.dto.request;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record RolePermissionRequest(

    @NotEmpty(message = "Role codes is required")
    List<String> roleCodes

) {}
