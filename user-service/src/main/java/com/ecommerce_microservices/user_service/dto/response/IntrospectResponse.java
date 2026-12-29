package com.ecommerce_microservices.user_service.dto.response;

import lombok.Builder;
import java.util.Set;

@Builder
public record IntrospectResponse(

    boolean active,
    String accountId,
    Set<String> roles

) {}
