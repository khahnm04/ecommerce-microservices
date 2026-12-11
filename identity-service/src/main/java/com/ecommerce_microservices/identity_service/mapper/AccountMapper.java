package com.ecommerce_microservices.identity_service.mapper;

import com.ecommerce_microservices.identity_service.dto.request.RegisterRequest;
import com.ecommerce_microservices.identity_service.dto.request.CreateAccountAdminRequest;
import com.ecommerce_microservices.identity_service.dto.response.CreateAccountAdminResponse;
import com.ecommerce_microservices.identity_service.dto.request.CreateAdminRequest;
import com.ecommerce_microservices.identity_service.dto.response.RegisterResponse;
import com.ecommerce_microservices.identity_service.entity.Account;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AccountMapper {

    @Mapping(target = "password", ignore = true)
    Account toAccount(RegisterRequest request);

    @Mapping(target = "password", ignore = true)
    @Mapping(target = "roles", ignore = true)
    Account toAccount(CreateAccountAdminRequest request);

    RegisterResponse toRegisterResponse(Account account);

    CreateAdminRequest toCreateAdminRequest(CreateAccountAdminRequest request);

    @Mapping(target = "roles", ignore = true)
    CreateAccountAdminResponse toCreateAccountAdminResponse(Account account);

}
