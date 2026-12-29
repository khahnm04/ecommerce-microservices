package com.ecommerce_microservices.user_service.mapper;

import com.ecommerce_microservices.user_service.dto.request.CreateRoleRequest;
import com.ecommerce_microservices.user_service.dto.request.UpdateRoleRequest;
import com.ecommerce_microservices.user_service.dto.response.RoleDetailResponse;
import com.ecommerce_microservices.user_service.dto.response.RolePageResponse;
import com.ecommerce_microservices.user_service.dto.response.CreateRoleResponse;
import com.ecommerce_microservices.user_service.dto.response.UpdateRoleResponse;
import com.ecommerce_microservices.user_service.dto.response.RolePermissionResponse;
import com.ecommerce_microservices.user_service.entity.Role;
import com.ecommerce_microservices.user_service.entity.Permission;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface RoleMapper {

    RoleDetailResponse toRoleDetailResponse(Role role);
    RoleDetailResponse.PermissionItem toPermissionItem(Permission permission);

    RolePageResponse toRolePageResponse(Role role);

    RolePermissionResponse toRolePermissionResponse(Role role);

    // Create Role
    @Mapping(target = "permissions", ignore = true)
    Role toRole(CreateRoleRequest request);

    CreateRoleResponse toCreateRoleResponse(Role role);

    // Update Role
    @Mapping(target = "permissions", ignore = true)
    void updateRole(@MappingTarget Role role, UpdateRoleRequest request);

    UpdateRoleResponse toUpdateRoleResponse(Role role);

    // Common
    default String toPermissionCode(Permission permission) {
        return permission.getCode();
    }

}
