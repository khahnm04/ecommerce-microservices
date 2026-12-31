package com.ecommerce_microservices.product_service.dto.response;

import lombok.Builder;
import java.util.List;

@Builder
public record RolePermissionResponse(

    String roleCode,
    List<String> permissionCodes

) {}
