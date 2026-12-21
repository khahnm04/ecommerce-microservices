package com.ecommerce_microservices.product_service.dto.response;

import lombok.Builder;
import java.util.List;
import java.util.UUID;

@Builder(toBuilder = true)
public record RolePermissionResponse(

    UUID id,
    String code,
    String name,
    String description,
    List<String> permissions

) {}
