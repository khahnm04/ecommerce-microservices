package com.ecommerce_microservices.order_service.service;

import com.ecommerce_microservices.order_service.dto.request.CreateOrderRequest;
import com.ecommerce_microservices.order_service.dto.response.CreateOrderResponse;
import java.util.UUID;

public interface OrderService {

    CreateOrderResponse createOrder(UUID accountId, CreateOrderRequest request);

}
