package com.ecommerce_microservices.user_service.mapper;

import com.ecommerce_microservices.user_service.dto.request.CreateRoleRequest;
import com.ecommerce_microservices.user_service.dto.request.UpdateRoleRequest;
import com.ecommerce_microservices.user_service.dto.response.RoleDetailResponse;
import com.ecommerce_microservices.user_service.dto.response.RolePageResponse;
import com.ecommerce_microservices.user_service.dto.response.CreateRoleResponse;
import com.ecommerce_microservices.user_service.dto.response.UpdateRoleResponse;
import com.ecommerce_microservices.user_service.dto.response.RolePermissionResponse;
import com.ecommerce_microservices.user_service.entity.Role;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface RoleMapper {

    @Mapping(target = "permissions", ignore = true)
    Role toRole(CreateRoleRequest request);

    @Mapping(target = "permissions", ignore = true)
    RoleDetailResponse toRoleDetailResponse(Role role);

    RolePageResponse toRolePageResponse(Role role);

    @Mapping(target = "permissions", ignore = true)
    RolePermissionResponse toRolePermissionResponse(Role role);

    @Mapping(target = "permissions", ignore = true)
    CreateRoleResponse toCreateRoleResponse(Role role);

    @Mapping(target = "permissions", ignore = true)
    UpdateRoleResponse toUpdateRoleResponse(Role role);

    @Mapping(target = "permissions", ignore = true)
    void updateRole(@MappingTarget Role role, UpdateRoleRequest request);

}
