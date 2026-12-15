package com.ecommerce_microservices.user_service.mapper;

import com.ecommerce_microservices.user_service.dto.request.CreateCustomerRequest;
import com.ecommerce_microservices.user_service.dto.request.UpdateCustomerRequest;
import com.ecommerce_microservices.user_service.dto.response.CustomerDetailResponse;
import com.ecommerce_microservices.user_service.dto.response.CustomerPageResponse;
import com.ecommerce_microservices.user_service.entity.Customer;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CustomerMapper {

    Customer toCustomer(CreateCustomerRequest request);

    CustomerDetailResponse toCustomerDetailResponse(Customer customer);

    CustomerPageResponse toCustomerPageResponse(Customer customer);

    void updateCustomer(@MappingTarget Customer customer, UpdateCustomerRequest request);

}
