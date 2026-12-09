package com.ecommerce_microservices.identity_service.service;

import com.ecommerce_microservices.identity_service.dto.request.RoleSearchRequest;
import com.ecommerce_microservices.identity_service.dto.request.CreateRoleRequest;
import com.ecommerce_microservices.identity_service.dto.request.UpdateRoleRequest;
import com.ecommerce_microservices.identity_service.dto.response.PageResponse;
import com.ecommerce_microservices.identity_service.dto.response.RoleDetailResponse;
import com.ecommerce_microservices.identity_service.dto.response.RolePageResponse;
import com.ecommerce_microservices.identity_service.dto.response.CreateRoleResponse;
import com.ecommerce_microservices.identity_service.dto.response.UpdateRoleResponse;
import java.util.UUID;

public interface RoleService {

    RoleDetailResponse getRoleDetailById(UUID id);

    PageResponse<RolePageResponse> getAllRoles(int page, int size, RoleSearchRequest request);

    CreateRoleResponse createRole(CreateRoleRequest request);

    UpdateRoleResponse updateRole(UUID id, UpdateRoleRequest request);

    void restoreRole(UUID id);

    void softDeleteRole(UUID id);

    void hardDeleteRole(UUID id);

}
