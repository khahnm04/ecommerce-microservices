package com.ecommerce_microservices.order_service.controller;

import com.ecommerce_microservices.order_service.dto.request.CreateOrderRequest;
import com.ecommerce_microservices.order_service.dto.response.ApiResponse;
import com.ecommerce_microservices.order_service.dto.response.CreateOrderResponse;
import com.ecommerce_microservices.order_service.service.OrderService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    ApiResponse<CreateOrderResponse> createOrder(
        @AuthenticationPrincipal Jwt jwt,
        @Valid @RequestBody CreateOrderRequest request
    ) {
        UUID accountId = UUID.fromString(Objects.requireNonNull(jwt.getSubject()));
        var data = orderService.createOrder(accountId, request);
        return ApiResponse.<CreateOrderResponse>builder()
            .code(HttpStatus.CREATED.value())
            .message("Order created successfully")
            .data(data)
            .build();
    }

}
