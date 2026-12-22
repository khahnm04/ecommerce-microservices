package com.ecommerce_microservices.inventory_service.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Builder;
import java.util.List;

@Builder
public record RolePermissionRequest(

    @NotEmpty(message = "Role codes is required")
    List<String> roleCodes

) {}
