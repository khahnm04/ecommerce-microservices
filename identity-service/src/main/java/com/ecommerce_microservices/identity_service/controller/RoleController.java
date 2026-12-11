package com.ecommerce_microservices.identity_service.controller;

import com.ecommerce_microservices.identity_service.dto.request.RoleSearchRequest;
import com.ecommerce_microservices.identity_service.dto.request.CreateRoleRequest;
import com.ecommerce_microservices.identity_service.dto.request.UpdateRoleRequest;
import com.ecommerce_microservices.identity_service.dto.response.ApiResponse;
import com.ecommerce_microservices.identity_service.dto.response.PageResponse;
import com.ecommerce_microservices.identity_service.dto.response.RoleDetailResponse;
import com.ecommerce_microservices.identity_service.dto.response.RolePageResponse;
import com.ecommerce_microservices.identity_service.dto.response.CreateRoleResponse;
import com.ecommerce_microservices.identity_service.dto.response.UpdateRoleResponse;
import com.ecommerce_microservices.identity_service.service.RoleService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.HttpStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("${api.prefix}/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('role:view')")
    ApiResponse<RoleDetailResponse> getRoleDetailById(
        @PathVariable UUID id
    ) {
        var data = roleService.getRoleDetailById(id);
        return ApiResponse.<RoleDetailResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Role details retrieved successfully")
            .data(data)
            .build();
    }

    @GetMapping
    @PreAuthorize("hasAuthority('role:view')")
    ApiResponse<PageResponse<RolePageResponse>> getAllRoles(
        @RequestParam(required = false, defaultValue = "1") @Min(1) int page,
        @RequestParam(required = false, defaultValue = "10") @Min(1) @Max(100) int size,
        RoleSearchRequest request
    ) {
        var data = roleService.getAllRoles(page, size, request);
        return ApiResponse.<PageResponse<RolePageResponse>>builder()
            .code(HttpStatus.OK.value())
            .message("Roles retrieved successfully")
            .data(data)
            .build();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('role:create')")
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<CreateRoleResponse> createRole(
        @Valid @RequestBody CreateRoleRequest request
    ) {
        var data = roleService.createRole(request);
        return ApiResponse.<CreateRoleResponse>builder()
            .code(HttpStatus.CREATED.value())
            .message("Role created successfully")
            .data(data)
            .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('role:update')")
    ApiResponse<UpdateRoleResponse> updateRole(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateRoleRequest request
    ) {
        var data = roleService.updateRole(id, request);
        return ApiResponse.<UpdateRoleResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Role updated successfully")
            .data(data)
            .build();
    }

    @PatchMapping("/{id}/restore")
    @PreAuthorize("hasAuthority('role:trash')")
    ApiResponse<Void> restoreRole(
        @PathVariable UUID id
    ) {
        roleService.restoreRole(id);
        return ApiResponse.<Void>builder()
            .code(HttpStatus.OK.value())
            .message("=Role restored successfully")
            .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('role:trash')")
    ApiResponse<Void> softDeleteRole(
        @PathVariable UUID id
    ) {
        roleService.softDeleteRole(id);
        return ApiResponse.<Void>builder()
            .code(HttpStatus.OK.value())
            .message("Role soft deleted successfully")
            .build();
    }

    @DeleteMapping("/{id}/hard")
    @PreAuthorize("hasAuthority('role:delete')")
    ApiResponse<Void> hardDeleteRole(
        @PathVariable UUID id
    ) {
        roleService.hardDeleteRole(id);
        return ApiResponse.<Void>builder()
            .code(HttpStatus.OK.value())
            .message("Role deleted successfully")
            .build();
    }

}
