package com.ecommerce_microservices.identity_service.service;

import com.ecommerce_microservices.identity_service.dto.response.PermissionResponse;
import java.util.List;

public interface PermissionService {

    List<PermissionResponse> getAllPermissions();

}
