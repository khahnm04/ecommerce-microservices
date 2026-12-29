package com.ecommerce_microservices.user_service.controller.internal;

import com.ecommerce_microservices.user_service.dto.request.RolePermissionRequest;
import com.ecommerce_microservices.user_service.dto.response.ApiResponse;
import com.ecommerce_microservices.user_service.dto.response.RolePermissionResponse;
import com.ecommerce_microservices.user_service.service.RoleService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.List;

@Validated
@RestController
@RequestMapping("/internal/api/v1/roles")
@RequiredArgsConstructor
public class InternalRoleController {

    private final RoleService roleService;

    @GetMapping("/permissions")
    ApiResponse<List<RolePermissionResponse>> getPermissionsByRoleNames(
        @Valid @RequestBody RolePermissionRequest request
    ) {
        var data = roleService.getPermissionByRoleCodes(request.roleCodes());
        return ApiResponse.<List<RolePermissionResponse>>builder()
            .code(HttpStatus.OK.value())
            .message("Role permissions retrieved successfully")
            .data(data)
            .build();
    }

}
