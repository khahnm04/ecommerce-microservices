package com.ecommerce_microservices.product_service.controller;

import com.ecommerce_microservices.product_service.dto.request.CreateProductRequest;
import com.ecommerce_microservices.product_service.dto.request.ProductSearchRequest;
import com.ecommerce_microservices.product_service.dto.request.UpdateProductRequest;
import com.ecommerce_microservices.product_service.dto.response.ApiResponse;
import com.ecommerce_microservices.product_service.dto.response.PageResponse;
import com.ecommerce_microservices.product_service.dto.response.ProductDetailResponse;
import com.ecommerce_microservices.product_service.dto.response.ProductPageResponse;
import com.ecommerce_microservices.product_service.dto.response.CreateProductResponse;
import com.ecommerce_microservices.product_service.dto.response.UpdateProductResponse;
import com.ecommerce_microservices.product_service.service.ProductService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.HttpStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.UUID;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    @GetMapping("/{id}")
    ApiResponse<ProductDetailResponse> getProductDetailById(
        @PathVariable UUID id
    ) {
        var data = productService.getProductDetailById(id);
        return ApiResponse.<ProductDetailResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Product details retrieved successfully")
            .data(data)
            .build();
    }

    @GetMapping
    ApiResponse<PageResponse<ProductPageResponse>> getAllProducts(
        @RequestParam(required = false, defaultValue = "1") @Min(1) int page,
        @RequestParam(required = false, defaultValue = "10") @Min(1) @Max(100) int size,
        ProductSearchRequest request
    ) {
        var data = productService.getAllProducts(page, size, request);
        return ApiResponse.<PageResponse<ProductPageResponse>>builder()
            .code(HttpStatus.OK.value())
            .message("Products retrieved successfully")
            .data(data)
            .build();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('product:create')")
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<CreateProductResponse> createProduct(
        @Valid @RequestBody CreateProductRequest request
    ) {
        var data = productService.createProduct(request);
        return ApiResponse.<CreateProductResponse>builder()
            .code(HttpStatus.CREATED.value())
            .message("Product created successfully")
            .data(data)
            .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('product:update')")
    ApiResponse<UpdateProductResponse> updateProduct(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateProductRequest request
    ) {
        var data = productService.updateProduct(id, request);
        return ApiResponse.<UpdateProductResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Product updated successfully")
            .data(data)
            .build();
    }

    @PatchMapping("/{id}/restore")
    @PreAuthorize("hasAuthority('product:trash')")
    ApiResponse<Void> restoreProduct(
        @PathVariable UUID id
    ) {
        productService.restoreProduct(id);
        return ApiResponse.<Void>builder()
            .code(HttpStatus.OK.value())
            .message("Product restored successfully")
            .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('product:trash')")
    ApiResponse<Void> softDeleteProduct(
        @PathVariable UUID id
    ) {
        productService.softDeleteProduct(id);
        return ApiResponse.<Void>builder()
            .code(HttpStatus.OK.value())
            .message("Product soft deleted successfully")
            .build();
    }

    @DeleteMapping("/{id}/hard")
    @PreAuthorize("hasAuthority('product:delete')")
    ApiResponse<Void> hardDeleteProduct(
        @PathVariable UUID id
    ) {
        productService.hardDeleteProduct(id);
        return ApiResponse.<Void>builder()
            .code(HttpStatus.OK.value())
            .message("Product deleted successfully")
            .build();
    }

}
