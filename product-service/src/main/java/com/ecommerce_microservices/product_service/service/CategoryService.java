package com.ecommerce_microservices.product_service.service;

import com.ecommerce_microservices.product_service.dto.request.CategorySearchRequest;
import com.ecommerce_microservices.product_service.dto.request.CreateCategoryRequest;
import com.ecommerce_microservices.product_service.dto.request.UpdateCategoryRequest;
import com.ecommerce_microservices.product_service.dto.response.PageResponse;
import com.ecommerce_microservices.product_service.dto.response.CategoryDetailResponse;
import com.ecommerce_microservices.product_service.dto.response.CategoryPageResponse;
import com.ecommerce_microservices.product_service.dto.response.CreateCategoryResponse;
import com.ecommerce_microservices.product_service.dto.response.UpdateCategoryResponse;
import java.util.UUID;

public interface CategoryService {

    CategoryDetailResponse getCategoryDetailById(UUID id);

    PageResponse<CategoryPageResponse> getAllCategories(int page, int size, CategorySearchRequest request);

    CreateCategoryResponse createCategory(CreateCategoryRequest request);

    UpdateCategoryResponse updateCategory(UUID id, UpdateCategoryRequest request);

    void restoreCategory(UUID id);

    void softDeleteCategory(UUID id);

    void hardDeleteCategory(UUID id);

}
