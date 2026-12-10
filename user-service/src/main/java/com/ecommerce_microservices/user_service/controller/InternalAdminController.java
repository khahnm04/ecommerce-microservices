package com.ecommerce_microservices.user_service.controller;

import com.ecommerce_microservices.user_service.dto.request.CreateAdminRequest;
import com.ecommerce_microservices.user_service.dto.response.ApiResponse;
import com.ecommerce_microservices.user_service.dto.response.CreateAdminResponse;
import com.ecommerce_microservices.user_service.service.AdminService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/internal/${api.prefix}/admins")
@RequiredArgsConstructor
public class InternalAdminController {

    private final AdminService adminService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<CreateAdminResponse> createAccount(
        @Valid @RequestBody CreateAdminRequest request
    ) {
        var data = adminService.createAdmin(request);
        return ApiResponse.<CreateAdminResponse>builder()
            .code(HttpStatus.CREATED.value())
            .message("Admin created successfully")
            .data(data)
            .build();
    }

}
