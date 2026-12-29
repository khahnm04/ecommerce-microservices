package com.ecommerce_microservices.user_service.controller.internal;

import com.ecommerce_microservices.user_service.dto.response.ApiResponse;
import com.ecommerce_microservices.user_service.dto.response.CustomerDetailResponse;
import com.ecommerce_microservices.user_service.service.CustomerService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/internal/api/v1/customers")
@RequiredArgsConstructor
public class InternalCustomerController {

    private final CustomerService customerService;

    @GetMapping
    public ApiResponse<CustomerDetailResponse> getCustomerByAccountId(
        @RequestParam UUID accountId
    ) {
        var data = customerService.getCustomerDetailByAccountId(accountId);
        return ApiResponse.<CustomerDetailResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Customer retrieved successfully")
            .data(data)
            .build();
    }

}
