package com.ecommerce_microservices.product_service.controller;

import com.ecommerce_microservices.product_service.dto.response.ApiResponse;
import com.ecommerce_microservices.product_service.dto.request.CheckProductStockRequest;
import com.ecommerce_microservices.product_service.dto.response.ProductStockValidationResponse;
import com.ecommerce_microservices.product_service.service.ProductService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/api/v1/products")
public class InternalProductController {

    private final ProductService productService;

    @PostMapping("/validate-stocks")
    ApiResponse<List<ProductStockValidationResponse>> validateStocks(
        @RequestBody @Valid CheckProductStockRequest request
    ) {
//        var data = productService.validateProductStock(request);
//        return ApiResponse.<List<ProductStockValidationResponse>>builder()
//            .code(HttpStatus.OK.value())
//            .message("Products validated successfully")
//            .data(data)
//            .build();

        return null;
    }

}
