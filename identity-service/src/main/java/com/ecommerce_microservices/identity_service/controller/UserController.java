package com.ecommerce_microservices.identity_service.controller;

import com.ecommerce_microservices.identity_service.dto.response.ApiResponse;
import com.ecommerce_microservices.identity_service.dto.request.CreateUserRequest;
import com.ecommerce_microservices.identity_service.dto.response.CreateUserResponse;
import com.ecommerce_microservices.identity_service.dto.response.UserDetailResponse;
import com.ecommerce_microservices.identity_service.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    @PostMapping
    ApiResponse<CreateUserResponse> createUser(
        @RequestBody @Valid CreateUserRequest request
    ) {
        var data = userService.createUser(request);
        return ApiResponse.<CreateUserResponse>builder()
            .code(HttpStatus.CREATED.value())
            .message("Account created successfully")
            .data(data)
            .build();
    }

    @GetMapping("/me")
    ApiResponse<UserDetailResponse> getMyInfo(
        @AuthenticationPrincipal Jwt jwt
    ) {
        var userId = jwt.getSubject();
        var data = userService.myInfo(userId);
        return ApiResponse.<UserDetailResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Account info retrieved successfully")
            .data(data)
            .build();
    }

    @GetMapping
    ApiResponse<List<UserDetailResponse>> getAllUsers() {
        var data = userService.getAllUsers();
        return ApiResponse.<List<UserDetailResponse>>builder()
            .code(HttpStatus.OK.value())
            .message("Users retrieved successfully")
            .data(data)
            .build();
    }

    @PatchMapping("/avatar")
    ApiResponse<String> updateAvatar(
        @AuthenticationPrincipal Jwt jwt,
        @RequestParam MultipartFile file
    ) {
        var userId = jwt.getSubject();
        var data = userService.updateAvatar(userId, file);
        return ApiResponse.<String>builder()
            .code(HttpStatus.OK.value())
            .message("Avatar updated successfully")
            .data(data)
            .build();
    }

}
