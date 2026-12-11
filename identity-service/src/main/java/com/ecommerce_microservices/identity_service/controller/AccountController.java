package com.ecommerce_microservices.identity_service.controller;

import com.ecommerce_microservices.identity_service.dto.request.CreateAccountAdminRequest;
import com.ecommerce_microservices.identity_service.dto.response.ApiResponse;
import com.ecommerce_microservices.identity_service.dto.response.CreateAccountAdminResponse;
import com.ecommerce_microservices.identity_service.service.AccountService;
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
@RequestMapping("${api.prefix}/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping("/admins")
    @ResponseStatus(HttpStatus.CREATED)
    // @PreAuthorize("hasAuthority('admin:create')")
    ApiResponse<CreateAccountAdminResponse> createAccountAdmin(
        @Valid @RequestBody CreateAccountAdminRequest request
    ) {
        var data = accountService.createAccountAdmin(request);
        return ApiResponse.<CreateAccountAdminResponse>builder()
            .code(HttpStatus.CREATED.value())
            .message("Account admin created successfully")
            .data(data)
            .build();
    }

}
