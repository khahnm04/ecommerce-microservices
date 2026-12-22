package com.ecommerce_microservices.inventory_service.service;

import com.ecommerce_microservices.inventory_service.client.UserClient;
import com.ecommerce_microservices.inventory_service.exception.ErrorCode;
import com.ecommerce_microservices.inventory_service.exception.InventoryServiceException;
import com.ecommerce_microservices.inventory_service.dto.request.RolePermissionRequest;
import com.ecommerce_microservices.inventory_service.dto.response.RolePermissionResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;

import static com.ecommerce_microservices.inventory_service.constant.CacheConstant.ROLE_PERMISSIONS_CACHE;

@Service
@RequiredArgsConstructor
public class RolePermissionService {

    private final UserClient userClient;

    @Cacheable(value = ROLE_PERMISSIONS_CACHE, key = "#roleCodes")
    public List<RolePermissionResponse> getPermissionByRoleCodes(String authorization, List<String> roleCodes) {
        RolePermissionRequest request = RolePermissionRequest.builder()
            .roleCodes(roleCodes)
            .build();

        var response = userClient.getPermissionByRoleCodes(authorization, request);
        if (response == null || response.code() != 200 || response.data() == null) {
            throw new InventoryServiceException(ErrorCode.EXTERNAL_SERVICE_ERROR);
        }
        return response.data();
    }

}
