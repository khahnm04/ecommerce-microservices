package com.ecommerce_microservices.user_service.mapper;

import com.ecommerce_microservices.user_service.dto.request.CreateAdminRequest;
import com.ecommerce_microservices.user_service.dto.request.UpdateAdminRequest;
import com.ecommerce_microservices.user_service.dto.response.AdminDetailResponse;
import com.ecommerce_microservices.user_service.dto.response.AdminPageResponse;
import com.ecommerce_microservices.user_service.dto.response.CreateAdminResponse;
import com.ecommerce_microservices.user_service.dto.response.UpdateAdminResponse;
import com.ecommerce_microservices.user_service.entity.Admin;
import com.ecommerce_microservices.user_service.entity.Account;
import com.ecommerce_microservices.user_service.entity.Role;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AdminMapper {

    // Get admin detail
    @Mapping(target = "accountId", source = "account.id")
    @Mapping(target = "email", source = "account.email")
    @Mapping(target = "phone", source = "account.phone")
    @Mapping(target = "status", source = "account.status")
    @Mapping(target = "roles", source = "account.roles")
    AdminDetailResponse toAdminDetailResponse(Admin admin);

    AdminDetailResponse.RoleItem toRoleItem(Role role);

    // Get admin page
    @Mapping(target = "accountId", source = "account.id")
    @Mapping(target = "email", source = "account.email")
    @Mapping(target = "phone", source = "account.phone")
    @Mapping(target = "status", source = "account.status")
    AdminPageResponse toAdminPageResponse(Admin admin);

    // Create admin
    Admin toAdmin(CreateAdminRequest request);

    @Mapping(target = "password", ignore = true)
    @Mapping(target = "roles", ignore = true)
    Account toAccount(CreateAdminRequest request);

    @Mapping(target = "accountId", source = "account.id")
    @Mapping(target = "email", source = "account.email")
    @Mapping(target = "phone", source = "account.phone")
    @Mapping(target = "status", source = "account.status")
    @Mapping(target = "roles", source = "account.roles")
    CreateAdminResponse toCreateAdminResponse(Admin admin);

    // Update admin
    void updateAdmin(@MappingTarget Admin admin, UpdateAdminRequest request);

    @Mapping(target = "roles", ignore = true)
    void updateAccount(@MappingTarget Account account, UpdateAdminRequest request);

    @Mapping(target = "accountId", source = "account.id")
    @Mapping(target = "email", source = "account.email")
    @Mapping(target = "phone", source = "account.phone")
    @Mapping(target = "status", source = "account.status")
    @Mapping(target = "roles", source = "account.roles")
    UpdateAdminResponse toUpdateAdminResponse(Admin admin);

    // Common
    default String toRoleCode(Role role) {
        return role.getCode();
    }

}
