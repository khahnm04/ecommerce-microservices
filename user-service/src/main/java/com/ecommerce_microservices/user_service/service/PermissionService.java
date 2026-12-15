package com.ecommerce_microservices.user_service.service;

import com.ecommerce_microservices.user_service.dto.response.PermissionResponse;
import java.util.List;
import java.util.UUID;

public interface PermissionService {

    List<PermissionResponse> getAllPermissions();

    List<String> getPermissionCodes(UUID accountId, boolean isAdmin);

}
