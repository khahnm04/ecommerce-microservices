package com.ecommerce_microservices.user_service.mapper;

import com.ecommerce_microservices.user_service.dto.request.CreateCustomerRequest;
import com.ecommerce_microservices.user_service.dto.request.UpdateCustomerRequest;
import com.ecommerce_microservices.user_service.dto.response.CustomerDetailResponse;
import com.ecommerce_microservices.user_service.dto.response.CustomerPageResponse;
import com.ecommerce_microservices.user_service.dto.response.CreateCustomerResponse;
import com.ecommerce_microservices.user_service.dto.response.UpdateCustomerResponse;
import com.ecommerce_microservices.user_service.entity.Account;
import com.ecommerce_microservices.user_service.entity.Customer;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CustomerMapper {

    // Get customer detail
    @Mapping(target = "accountId", source = "account.id")
    @Mapping(target = "email", source = "account.email")
    @Mapping(target = "phone", source = "account.phone")
    @Mapping(target = "status", source = "account.status")
    CustomerDetailResponse toCustomerDetailResponse(Customer customer);

    // Get customer page
    @Mapping(target = "accountId", source = "account.id")
    @Mapping(target = "email", source = "account.email")
    @Mapping(target = "phone", source = "account.phone")
    @Mapping(target = "status", source = "account.status")
    CustomerPageResponse toCustomerPageResponse(Customer customer);

    // Create customer
    Customer toCustomer(CreateCustomerRequest request);

    @Mapping(target = "password", ignore = true)
    Account toAccount(CreateCustomerRequest request);

    @Mapping(target = "accountId", source = "account.id")
    @Mapping(target = "email", source = "account.email")
    @Mapping(target = "phone", source = "account.phone")
    @Mapping(target = "status", source = "account.status")
    CreateCustomerResponse toCreateCustomerResponse(Customer customer);

    // Update customer
    void updateCustomer(@MappingTarget Customer customer, UpdateCustomerRequest request);

    @Mapping(target = "roles", ignore = true)
    void updateAccount(@MappingTarget Account account, UpdateCustomerRequest request);

    @Mapping(target = "accountId", source = "account.id")
    @Mapping(target = "email", source = "account.email")
    @Mapping(target = "phone", source = "account.phone")
    @Mapping(target = "status", source = "account.status")
    UpdateCustomerResponse toUpdateCustomerResponse(Customer customer);

}
