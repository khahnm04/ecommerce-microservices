package com.ecommerce_microservices.user_service.controller;

import com.ecommerce_microservices.user_service.dto.request.AdminSearchRequest;
import com.ecommerce_microservices.user_service.dto.request.CreateAdminRequest;
import com.ecommerce_microservices.user_service.dto.request.UpdateAdminRequest;
import com.ecommerce_microservices.user_service.dto.response.ApiResponse;
import com.ecommerce_microservices.user_service.dto.response.PageResponse;
import com.ecommerce_microservices.user_service.dto.response.AdminDetailResponse;
import com.ecommerce_microservices.user_service.dto.response.AdminPageResponse;
import com.ecommerce_microservices.user_service.dto.response.CreateAdminResponse;
import com.ecommerce_microservices.user_service.dto.response.UpdateAdminResponse;
import com.ecommerce_microservices.user_service.dto.response.UpdateAvatarAdminResponse;
import com.ecommerce_microservices.user_service.service.AdminService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.Objects;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("${api.prefix}/admins")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/{id}")
    ApiResponse<AdminDetailResponse> getAdminDetailById(
        @PathVariable UUID id
    ) {
        var data = adminService.getAdminDetailById(id);
        return ApiResponse.<AdminDetailResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Admin details retrieved successfully")
            .data(data)
            .build();
    }

    @GetMapping
    ApiResponse<PageResponse<AdminPageResponse>> getAllAdmins(
        @RequestParam(required = false, defaultValue = "1") @Min(1) int page,
        @RequestParam(required = false, defaultValue = "10") @Min(1) @Max(100) int size,
        AdminSearchRequest request
    ) {
        var data = adminService.getAllAdmins(page, size, request);
        return ApiResponse.<PageResponse<AdminPageResponse>>builder()
            .code(HttpStatus.OK.value())
            .message("Admins retrieved successfully")
            .data(data)
            .build();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<CreateAdminResponse> createAdmin(
        @Valid @RequestBody CreateAdminRequest request
    ) {
        var data = adminService.createAdmin(request);
        return ApiResponse.<CreateAdminResponse>builder()
            .code(HttpStatus.CREATED.value())
            .message("Admin created successfully")
            .data(data)
            .build();
    }

    @PutMapping("/{id}")
    ApiResponse<UpdateAdminResponse> updateAdmin(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateAdminRequest request
    ) {
        var data = adminService.updateAdmin(id, request);
        return ApiResponse.<UpdateAdminResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Admin updated successfully")
            .data(data)
            .build();
    }

    @PatchMapping("/avatar")
    ApiResponse<UpdateAvatarAdminResponse> updateAvatar(
        @AuthenticationPrincipal Jwt jwt,
        @RequestParam MultipartFile file
    ) {
        UUID accountId = UUID.fromString(Objects.requireNonNull(jwt.getSubject()));
        var data = adminService.updateAvatar(accountId, file);
        return ApiResponse.<UpdateAvatarAdminResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Admin avatar updated successfully")
            .data(data)
            .build();
    }

    @PatchMapping("/{id}/restore")
    ApiResponse<Void> restoreAdmin(
        @PathVariable UUID id
    ) {
        adminService.restoreAdmin(id);
        return ApiResponse.<Void>builder()
            .code(HttpStatus.OK.value())
            .message("Admin restored successfully")
            .build();
    }

    @DeleteMapping("/{id}")
    ApiResponse<Void> softDeleteAdmin(
        @PathVariable UUID id
    ) {
        adminService.softDeleteAdmin(id);
        return ApiResponse.<Void>builder()
            .code(HttpStatus.OK.value())
            .message("Admin soft deleted successfully")
            .build();
    }

    @DeleteMapping("/{id}/hard")
    ApiResponse<Void> hardDeleteAdmin(
        @PathVariable UUID id
    ) {
        adminService.hardDeleteAdmin(id);
        return ApiResponse.<Void>builder()
            .code(HttpStatus.OK.value())
            .message("Admin deleted successfully")
            .build();
    }

}
