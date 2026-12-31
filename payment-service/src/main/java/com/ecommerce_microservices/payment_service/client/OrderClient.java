package com.ecommerce_microservices.payment_service.client;

import com.ecommerce_microservices.payment_service.dto.response.ApiResponse;
import com.ecommerce_microservices.payment_service.dto.response.OrderDetailResponse;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.bind.annotation.RequestParam;

@HttpExchange()
public interface OrderClient {

    @GetExchange("/internal/api/v1/orders")
    ApiResponse<OrderDetailResponse> getOrderDetailByOrderCode(
        @RequestParam String orderCode
    );

}
