package com.ecommerce_microservices.api_gateway.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import java.util.Set;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record IntrospectResponse(

    boolean active,
    String accountId,
    Set<String> roles

) {}
