package com.ecommerce_microservices.user_service.service;

import com.ecommerce_microservices.user_service.dto.response.PermissionResponse;
import java.util.List;

public interface PermissionService {

    List<PermissionResponse> getAllPermissions();

}
