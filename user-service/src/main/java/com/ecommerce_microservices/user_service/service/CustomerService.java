package com.ecommerce_microservices.user_service.service;

import com.ecommerce_microservices.user_service.dto.request.CustomerSearchRequest;
import com.ecommerce_microservices.user_service.dto.request.CreateCustomerRequest;
import com.ecommerce_microservices.user_service.dto.request.UpdateCustomerRequest;
import com.ecommerce_microservices.user_service.dto.response.PageResponse;
import com.ecommerce_microservices.user_service.dto.response.CustomerDetailResponse;
import com.ecommerce_microservices.user_service.dto.response.CustomerPageResponse;
import com.ecommerce_microservices.user_service.dto.response.CreateCustomerResponse;
import com.ecommerce_microservices.user_service.dto.response.UpdateCustomerResponse;
import java.util.UUID;

public interface CustomerService {

    CustomerDetailResponse getCustomerDetailById(UUID id);

    PageResponse<CustomerPageResponse> getAllCustomers(int page, int size, CustomerSearchRequest request);

    CustomerDetailResponse getCustomerDetailByAccountId(UUID accountId);

    CreateCustomerResponse createCustomer(CreateCustomerRequest request);

    UpdateCustomerResponse updateCustomer(UUID id, UpdateCustomerRequest request);

    void restoreCustomer(UUID id);

    void softDeleteCustomer(UUID id);

    void hardDeleteCustomer(UUID id);

}
