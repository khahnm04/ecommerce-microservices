package com.ecommerce_microservices.identity_service.controller;

import com.ecommerce_microservices.identity_service.dto.response.ApiResponse;
import com.ecommerce_microservices.identity_service.dto.response.PermissionResponse;
import com.ecommerce_microservices.identity_service.service.PermissionService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RestController
@RequestMapping("${api.prefix}/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    @GetMapping
    ApiResponse<List<PermissionResponse>> getAllPermissions() {
        var data = permissionService.getAllPermissions();
        return ApiResponse.<List<PermissionResponse>>builder()
            .code(HttpStatus.OK.value())
            .message("Get all permissions successfully")
            .data(data)
            .build();
    }

}
