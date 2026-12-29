package com.ecommerce_microservices.product_service.controller.internal;

import com.ecommerce_microservices.product_service.dto.response.ApiResponse;
import com.ecommerce_microservices.product_service.dto.response.ProductVariantResponse;
import com.ecommerce_microservices.product_service.service.ProductService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/internal/api/v1/products")
@RequiredArgsConstructor
public class InternalProductController {

    private final ProductService productService;

    @GetMapping("/product-variants")
    ApiResponse<List<ProductVariantResponse>> getProductVariantsByIds(
        @RequestParam Set<UUID> productVariantIds
    ) {
        var data = productService.getProductVariantsByIds(productVariantIds);
        return ApiResponse.<List<ProductVariantResponse>>builder()
            .code(HttpStatus.OK.value())
            .message("Product variants retrieved successfully")
            .data(data)
            .build();
    }

}
