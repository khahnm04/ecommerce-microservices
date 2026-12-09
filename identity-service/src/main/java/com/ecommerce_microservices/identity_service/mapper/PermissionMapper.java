package com.ecommerce_microservices.identity_service.mapper;

import com.ecommerce_microservices.identity_service.entity.Permission;
import com.ecommerce_microservices.identity_service.dto.response.PermissionResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PermissionMapper {

    PermissionResponse toPermissionResponse(Permission permission);

}
