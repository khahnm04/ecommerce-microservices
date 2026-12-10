package com.ecommerce_microservices.user_service.mapper;

import com.ecommerce_microservices.user_service.dto.response.CreateAdminResponse;
import com.ecommerce_microservices.user_service.entity.Admin;
import com.ecommerce_microservices.user_service.dto.request.CreateAdminRequest;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AdminMapper {

    Admin toAdmin(CreateAdminRequest request);

    CreateAdminResponse toCreateAdminResponse(Admin admin);

}
