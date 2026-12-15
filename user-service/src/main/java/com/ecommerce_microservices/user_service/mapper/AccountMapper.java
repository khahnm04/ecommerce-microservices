package com.ecommerce_microservices.user_service.mapper;

import com.ecommerce_microservices.user_service.dto.request.CreateAdminRequest;
import com.ecommerce_microservices.user_service.dto.request.UpdateAdminRequest;
import com.ecommerce_microservices.user_service.dto.request.CreateCustomerRequest;
import com.ecommerce_microservices.user_service.dto.request.UpdateCustomerRequest;
import com.ecommerce_microservices.user_service.dto.response.CreateAdminResponse;
import com.ecommerce_microservices.user_service.dto.response.UpdateAdminResponse;
import com.ecommerce_microservices.user_service.dto.response.CreateCustomerResponse;
import com.ecommerce_microservices.user_service.dto.response.UpdateCustomerResponse;
import com.ecommerce_microservices.user_service.entity.Account;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AccountMapper {

    // Admin
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "roles", ignore = true)
    Account toAccount(CreateAdminRequest request);

    @Mapping(target = "roles", ignore = true)
    CreateAdminResponse toCreateAdminResponse(Account account);

    @Mapping(target = "roles", ignore = true)
    UpdateAdminResponse toUpdateAdminResponse(Account account);

    @Mapping(target = "roles", ignore = true)
    void updateAccount(@MappingTarget Account account, UpdateAdminRequest request);

    // Customer
    @Mapping(target = "password", ignore = true)
    Account toAccount(CreateCustomerRequest request);

    CreateCustomerResponse toCreateCustomerResponse(Account account);

    UpdateCustomerResponse toUpdateCustomerResponse(Account account);

    void updateAccount(@MappingTarget Account account, UpdateCustomerRequest request);

}
