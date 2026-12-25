package com.ecommerce_microservices.product_service.service;

import com.ecommerce_microservices.product_service.dto.request.ProductSearchRequest;
import com.ecommerce_microservices.product_service.dto.request.CreateProductRequest;
import com.ecommerce_microservices.product_service.dto.request.UpdateProductRequest;
import com.ecommerce_microservices.product_service.dto.request.DeductStockQuantityRequest;
import com.ecommerce_microservices.product_service.dto.response.PageResponse;
import com.ecommerce_microservices.product_service.dto.response.ProductDetailResponse;
import com.ecommerce_microservices.product_service.dto.response.ProductPageResponse;
import com.ecommerce_microservices.product_service.dto.response.CreateProductResponse;
import com.ecommerce_microservices.product_service.dto.response.UpdateProductResponse;
import com.ecommerce_microservices.product_service.dto.response.ProductVariantResponse;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface ProductService {

    ProductDetailResponse getProductDetailById(UUID id);

    PageResponse<ProductPageResponse> getAllProducts(int page, int size, ProductSearchRequest request);

    List<ProductVariantResponse> getProductVariantsByIds(Set<UUID> productVariantIds);

    CreateProductResponse createProduct(CreateProductRequest request);

    UpdateProductResponse updateProduct(UUID id, UpdateProductRequest request);

    void deductStockQuantity(DeductStockQuantityRequest request);

    void restoreProduct(UUID id);

    void softDeleteProduct(UUID id);

    void hardDeleteProduct(UUID id);

}
