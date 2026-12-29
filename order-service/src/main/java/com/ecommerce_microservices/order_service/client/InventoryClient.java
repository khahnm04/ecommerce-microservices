package com.ecommerce_microservices.order_service.client;

import com.ecommerce_microservices.order_service.dto.request.CheckStockQuantityRequest;
import com.ecommerce_microservices.order_service.dto.response.ApiResponse;
import com.ecommerce_microservices.order_service.dto.response.CheckStockQuantityResponse;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.List;

@HttpExchange()
public interface InventoryClient {

    @PostExchange("/internal/api/v1/inventories/check-stock-quantities")
    ApiResponse<List<CheckStockQuantityResponse>> checkStockQuantity(
        @RequestBody CheckStockQuantityRequest request
    );

}
