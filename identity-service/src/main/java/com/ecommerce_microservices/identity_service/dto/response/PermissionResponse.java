package com.ecommerce_microservices.identity_service.dto.response;

import lombok.Builder;
import java.util.UUID;

@Builder
public record PermissionResponse(

    UUID id,
    String code,
    String name,
    String module

) {}
