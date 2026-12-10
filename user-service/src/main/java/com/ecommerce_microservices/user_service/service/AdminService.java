package com.ecommerce_microservices.user_service.service;

import com.ecommerce_microservices.user_service.dto.request.CreateAdminRequest;
import com.ecommerce_microservices.user_service.dto.response.CreateAdminResponse;

public interface AdminService {

    CreateAdminResponse createAdmin(CreateAdminRequest request);

}
