package com.ecommerce_microservices.order_service.controller.internal;

import com.ecommerce_microservices.order_service.dto.response.ApiResponse;
import com.ecommerce_microservices.order_service.dto.response.OrderDetailResponse;
import com.ecommerce_microservices.order_service.service.OrderService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/internal/api/v1/orders")
@RequiredArgsConstructor
public class InternalOrderController {

    private final OrderService orderService;

    @PostMapping
    ApiResponse<OrderDetailResponse> getOrderDetailByOrderCode(
        @RequestParam String orderCode
    ) {
        var data = orderService.getOrderDetailByOrderCode(orderCode);
        return ApiResponse.<OrderDetailResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Order details retrieved successfully")
            .data(data)
            .build();
    }

}
