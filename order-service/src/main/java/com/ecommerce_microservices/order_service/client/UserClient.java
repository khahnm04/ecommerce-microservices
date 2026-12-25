package com.ecommerce_microservices.order_service.client;

import com.ecommerce_microservices.order_service.dto.request.RolePermissionRequest;
import com.ecommerce_microservices.order_service.dto.response.ApiResponse;
import com.ecommerce_microservices.order_service.dto.response.RolePermissionResponse;
import com.ecommerce_microservices.order_service.dto.response.CustomerDetailResponse;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import java.util.UUID;

@HttpExchange()
public interface UserClient {

    @GetExchange("/internal/api/v1/roles/permissions")
    ApiResponse<List<RolePermissionResponse>> getPermissionByRoleCodes(
        @RequestHeader("Authorization") String authorization,
        @RequestBody RolePermissionRequest request
    );

    @GetExchange("/internal/api/v1/customers")
    ApiResponse<CustomerDetailResponse> getCustomerByAccountId(
        @RequestParam UUID accountId
    );

}
