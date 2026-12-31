package com.ecommerce_microservices.inventory_service.client;

import com.ecommerce_microservices.inventory_service.dto.response.ApiResponse;
import com.ecommerce_microservices.inventory_service.dto.response.RolePermissionResponse;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.http.HttpHeaders;
import java.util.List;

@HttpExchange()
public interface UserClient {

    @GetExchange("/internal/api/v1/roles")
    ApiResponse<List<RolePermissionResponse>> getRolePermissionsByRoleCodes(
        @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
        @RequestParam List<String> roleCodes
    );

}
