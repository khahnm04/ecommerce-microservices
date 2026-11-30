package com.ecommerce_microservices.api_gateway.client;

import com.ecommerce_microservices.api_gateway.dto.request.IntrospectRequest;
import com.ecommerce_microservices.api_gateway.dto.response.ApiResponse;
import com.ecommerce_microservices.api_gateway.dto.response.IntrospectResponse;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;
import org.springframework.web.bind.annotation.RequestBody;
import reactor.core.publisher.Mono;

@HttpExchange
public interface AuthenticationClient {

    @PostExchange("/api/v1/auth/introspect")
    Mono<ApiResponse<IntrospectResponse>> introspect(@RequestBody IntrospectRequest request);

}
