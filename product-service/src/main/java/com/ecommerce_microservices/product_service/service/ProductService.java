package com.ecommerce_microservices.product_service.service;

import com.ecommerce_microservices.product_service.dto.request.SearchRequest;
import com.ecommerce_microservices.product_service.dto.request.CreateProductRequest;
import com.ecommerce_microservices.product_service.dto.request.CheckProductStockRequest;
import com.ecommerce_microservices.product_service.dto.response.PageResponse;
import com.ecommerce_microservices.product_service.dto.response.CreateProductResponse;
import com.ecommerce_microservices.product_service.dto.response.ProductDetailResponse;
import com.ecommerce_microservices.product_service.dto.response.ProductStockValidationResponse;
import java.util.List;
import java.util.UUID;

public interface ProductService {

    ProductDetailResponse getProductDetailById(UUID id);

    CreateProductResponse createProduct(CreateProductRequest request);

}
