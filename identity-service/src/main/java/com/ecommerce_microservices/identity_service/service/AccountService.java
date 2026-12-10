package com.ecommerce_microservices.identity_service.service;

import com.ecommerce_microservices.identity_service.dto.request.CreateAccountAdminRequest;
import com.ecommerce_microservices.identity_service.dto.response.CreateAccountAdminResponse;

public interface AccountService {

    CreateAccountAdminResponse createAccountAdmin(CreateAccountAdminRequest request);

}
