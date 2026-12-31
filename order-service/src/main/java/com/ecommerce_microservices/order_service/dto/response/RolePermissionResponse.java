package com.ecommerce_microservices.order_service.dto.response;

import lombok.Builder;
import java.util.List;

@Builder
public record RolePermissionResponse(

    String roleCode,
    List<String> permissionCodes

) {}
