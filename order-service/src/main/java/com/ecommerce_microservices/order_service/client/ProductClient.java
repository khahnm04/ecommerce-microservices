package com.ecommerce_microservices.order_service.client;

import com.ecommerce_microservices.order_service.dto.response.ApiResponse;
import com.ecommerce_microservices.order_service.dto.request.CheckProductStockRequest;
import com.ecommerce_microservices.order_service.dto.response.ProductStockValidationResponse;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import java.util.List;

@HttpExchange
public interface ProductClient {

    @PostExchange("/internal/api/v1/products/validate-stocks")
    ApiResponse<List<ProductStockValidationResponse>> validateProductStock(
        @RequestBody @Valid CheckProductStockRequest request
    );

}
