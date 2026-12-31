package com.ecommerce_microservices.order_service.client;

import com.ecommerce_microservices.order_service.dto.response.ApiResponse;
import com.ecommerce_microservices.order_service.dto.response.RolePermissionResponse;
import com.ecommerce_microservices.order_service.dto.response.CustomerDetailResponse;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.HttpHeaders;
import java.util.List;
import java.util.UUID;

@HttpExchange()
public interface UserClient {

    @GetExchange("/internal/api/v1/roles")
    ApiResponse<List<RolePermissionResponse>> getRolePermissionsByRoleCodes(
        @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
        @RequestParam List<String> roleCodes
    );

    @GetExchange("/internal/api/v1/customers")
    ApiResponse<CustomerDetailResponse> getCustomerByAccountId(
        @RequestParam UUID accountId
    );

}
