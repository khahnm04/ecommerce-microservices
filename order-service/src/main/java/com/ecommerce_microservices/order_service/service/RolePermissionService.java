package com.ecommerce_microservices.order_service.service;

import com.ecommerce_microservices.order_service.client.UserClient;
import com.ecommerce_microservices.order_service.exception.ErrorCode;
import com.ecommerce_microservices.order_service.exception.OrderServiceException;
import com.ecommerce_microservices.order_service.dto.response.RolePermissionResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;

import static com.ecommerce_microservices.order_service.constant.CacheConstant.ROLE_PERMISSIONS_CACHE;

@Service
@RequiredArgsConstructor
public class RolePermissionService {

    private final UserClient userClient;

    @Cacheable(value = ROLE_PERMISSIONS_CACHE, key = "#roleCodes")
    public List<RolePermissionResponse> getRolePermissionsByRoleCodes(String authorization, List<String> roleCodes) {
        var response = userClient.getRolePermissionsByRoleCodes(authorization, roleCodes);
        if (response == null || response.code() != 200 || response.data() == null) {
            throw new OrderServiceException(ErrorCode.EXTERNAL_SERVICE_ERROR);
        }
        return response.data();
    }

}
