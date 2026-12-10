package com.ecommerce_microservices.identity_service.controller;

import com.ecommerce_microservices.identity_service.dto.response.ApiResponse;
import com.ecommerce_microservices.identity_service.service.PermissionService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/internal/${api.prefix}/permissions")
@RequiredArgsConstructor
public class InternalPermissionController {

    private final PermissionService permissionService;

    @GetMapping
    ApiResponse<List<String>> getAllPermissions(
        @RequestParam UUID accountId,
        @RequestParam boolean isAdmin
    ) {
        var data = permissionService.getPermissionCodes(accountId, isAdmin);
        return ApiResponse.<List<String>>builder()
            .code(HttpStatus.OK.value())
            .message("Get all permission codes successfully")
            .data(data)
            .build();
    }

}
