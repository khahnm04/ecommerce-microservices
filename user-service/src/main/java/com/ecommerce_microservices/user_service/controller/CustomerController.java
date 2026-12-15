package com.ecommerce_microservices.user_service.controller;

import com.ecommerce_microservices.user_service.dto.request.CustomerSearchRequest;
import com.ecommerce_microservices.user_service.dto.request.CreateCustomerRequest;
import com.ecommerce_microservices.user_service.dto.request.UpdateCustomerRequest;
import com.ecommerce_microservices.user_service.dto.response.ApiResponse;
import com.ecommerce_microservices.user_service.dto.response.PageResponse;
import com.ecommerce_microservices.user_service.dto.response.CustomerDetailResponse;
import com.ecommerce_microservices.user_service.dto.response.CustomerPageResponse;
import com.ecommerce_microservices.user_service.dto.response.CreateCustomerResponse;
import com.ecommerce_microservices.user_service.dto.response.UpdateCustomerResponse;
import com.ecommerce_microservices.user_service.service.CustomerService;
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
@RequestMapping("${api.prefix}/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('customer:view')")
    ApiResponse<CustomerDetailResponse> getCustomerDetailById(
        @PathVariable UUID id
    ) {
        var data = customerService.getCustomerDetailById(id);
        return ApiResponse.<CustomerDetailResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Customer details retrieved successfully")
            .data(data)
            .build();
    }

    @GetMapping
    @PreAuthorize("hasAuthority('customer:view')")
    ApiResponse<PageResponse<CustomerPageResponse>> getAllCustomers(
        @RequestParam(required = false, defaultValue = "1") @Min(1) int page,
        @RequestParam(required = false, defaultValue = "10") @Min(1) @Max(100) int size,
        CustomerSearchRequest request
    ) {
        var data = customerService.getAllCustomers(page, size, request);
        return ApiResponse.<PageResponse<CustomerPageResponse>>builder()
            .code(HttpStatus.OK.value())
            .message("Customers retrieved successfully")
            .data(data)
            .build();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<CreateCustomerResponse> createCustomer(
        @Valid @RequestBody CreateCustomerRequest request
    ) {
        var data = customerService.createCustomer(request);
        return ApiResponse.<CreateCustomerResponse>builder()
            .code(HttpStatus.CREATED.value())
            .message("Customer created successfully")
            .data(data)
            .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('customer:update')")
    ApiResponse<UpdateCustomerResponse> updateCustomer(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateCustomerRequest request
    ) {
        var data = customerService.updateCustomer(id, request);
        return ApiResponse.<UpdateCustomerResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Customer updated successfully")
            .data(data)
            .build();
    }

    @PatchMapping("/{id}/restore")
    @PreAuthorize("hasAuthority('customer:trash')")
    ApiResponse<Void> restoreCustomer(
        @PathVariable UUID id
    ) {
        customerService.restoreCustomer(id);
        return ApiResponse.<Void>builder()
            .code(HttpStatus.OK.value())
            .message("Customer restored successfully")
            .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('customer:trash')")
    ApiResponse<Void> softDeleteCustomer(
        @PathVariable UUID id
    ) {
        customerService.softDeleteCustomer(id);
        return ApiResponse.<Void>builder()
            .code(HttpStatus.OK.value())
            .message("Customer soft deleted successfully")
            .build();
    }

    @DeleteMapping("/{id}/hard")
    @PreAuthorize("hasAuthority('customer:delete')")
    ApiResponse<Void> hardDeleteCustomer(
        @PathVariable UUID id
    ) {
        customerService.hardDeleteCustomer(id);
        return ApiResponse.<Void>builder()
            .code(HttpStatus.OK.value())
            .message("Customer deleted successfully")
            .build();
    }

}
