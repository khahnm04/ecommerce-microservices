package com.ecommerce_microservices.inventory_service.client;

import com.ecommerce_microservices.inventory_service.dto.request.RolePermissionRequest;
import com.ecommerce_microservices.inventory_service.dto.response.ApiResponse;
import com.ecommerce_microservices.inventory_service.dto.response.RolePermissionResponse;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.List;

@HttpExchange()
public interface UserClient {

    @GetExchange("/internal/api/v1/roles/permissions")
    ApiResponse<List<RolePermissionResponse>> getPermissionByRoleCodes(
        @RequestHeader("Authorization") String authorization,
        @RequestBody RolePermissionRequest request
    );

}
