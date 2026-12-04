package com.ecommerce_microservices.order_service.service;

import com.ecommerce_microservices.order_service.dto.request.CreateOrderRequest;
import com.ecommerce_microservices.order_service.dto.response.CreateOrderResponse;

public interface OrderService {

    CreateOrderResponse createOrder(String userId, CreateOrderRequest request);

}
