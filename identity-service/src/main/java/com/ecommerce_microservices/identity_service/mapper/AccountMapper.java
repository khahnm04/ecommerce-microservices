package com.ecommerce_microservices.identity_service.mapper;

import com.ecommerce_microservices.identity_service.dto.request.RegisterRequest;
import com.ecommerce_microservices.identity_service.dto.response.RegisterResponse;
import com.ecommerce_microservices.identity_service.entity.Account;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AccountMapper {

    @Mapping(target = "password", ignore = true)
    Account toAccount(RegisterRequest request);

    RegisterResponse toRegisterResponse(Account account);

}
