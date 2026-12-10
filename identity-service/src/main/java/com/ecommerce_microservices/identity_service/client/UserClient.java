package com.ecommerce_microservices.identity_service.client;

import com.ecommerce_microservices.identity_service.dto.request.CreateAdminRequest;
import com.ecommerce_microservices.identity_service.dto.response.ApiResponse;
import com.ecommerce_microservices.identity_service.dto.response.CreateAdminResponse;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;
import org.springframework.web.bind.annotation.RequestBody;

@HttpExchange()
public interface UserClient {

    @PostExchange("/internal/api/v1/admins")
    ApiResponse<CreateAdminResponse> createAdmin(@RequestBody CreateAdminRequest request);

}
