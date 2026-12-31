package com.ecommerce_microservices.order_service.service;

import com.ecommerce_microservices.order_service.dto.request.CreateOrderRequest;
import com.ecommerce_microservices.order_service.dto.response.CreateOrderResponse;
import com.ecommerce_microservices.order_service.dto.response.OrderDetailResponse;
import java.util.UUID;

public interface OrderService {

    OrderDetailResponse getOrderDetailByOrderCode(String orderCode);

    CreateOrderResponse createOrder(UUID accountId, CreateOrderRequest request);

}
