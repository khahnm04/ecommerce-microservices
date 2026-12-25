package com.ecommerce_microservices.order_service.client;

import com.ecommerce_microservices.order_service.dto.response.ApiResponse;
import com.ecommerce_microservices.order_service.dto.response.ProductVariantResponse;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@HttpExchange()
public interface ProductClient {

    @GetExchange("/internal/api/v1/products/product-variants")
    ApiResponse<List<ProductVariantResponse>> getProductVariantsByIds(
        @RequestParam Set<UUID> productVariantIds
    );

}
