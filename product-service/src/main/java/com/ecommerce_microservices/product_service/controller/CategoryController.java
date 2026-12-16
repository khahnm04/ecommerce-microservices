package com.ecommerce_microservices.product_service.controller;

import com.ecommerce_microservices.product_service.dto.request.CategorySearchRequest;
import com.ecommerce_microservices.product_service.dto.request.CreateCategoryRequest;
import com.ecommerce_microservices.product_service.dto.request.UpdateCategoryRequest;
import com.ecommerce_microservices.product_service.dto.response.ApiResponse;
import com.ecommerce_microservices.product_service.dto.response.PageResponse;
import com.ecommerce_microservices.product_service.dto.response.CategoryDetailResponse;
import com.ecommerce_microservices.product_service.dto.response.CategoryPageResponse;
import com.ecommerce_microservices.product_service.dto.response.CreateCategoryResponse;
import com.ecommerce_microservices.product_service.dto.response.UpdateCategoryResponse;
import com.ecommerce_microservices.product_service.service.CategoryService;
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
@RequestMapping("${api.prefix}/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('category:view')")
    ApiResponse<CategoryDetailResponse> getCategoryDetailById(
        @PathVariable UUID id
    ) {
        var data = categoryService.getCategoryDetailById(id);
        return ApiResponse.<CategoryDetailResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Category details retrieved successfully")
            .data(data)
            .build();
    }

    @GetMapping
    @PreAuthorize("hasAuthority('category:view')")
    ApiResponse<PageResponse<CategoryPageResponse>> getAllCategories(
        @RequestParam(required = false, defaultValue = "1") @Min(1) int page,
        @RequestParam(required = false, defaultValue = "10") @Min(1) @Max(100) int size,
        CategorySearchRequest request
    ) {
        var data = categoryService.getAllCategories(page, size, request);
        return ApiResponse.<PageResponse<CategoryPageResponse>>builder()
            .code(HttpStatus.OK.value())
            .message("Categories retrieved successfully")
            .data(data)
            .build();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('category:create')")
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<CreateCategoryResponse> createCategory(
        @Valid @RequestBody CreateCategoryRequest request
    ) {
        var data = categoryService.createCategory(request);
        return ApiResponse.<CreateCategoryResponse>builder()
            .code(HttpStatus.CREATED.value())
            .message("Category created successfully")
            .data(data)
            .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('category:update')")
    ApiResponse<UpdateCategoryResponse> updateCategory(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateCategoryRequest request
    ) {
        var data = categoryService.updateCategory(id, request);
        return ApiResponse.<UpdateCategoryResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Category updated successfully")
            .data(data)
            .build();
    }

    @PatchMapping("/{id}/restore")
    @PreAuthorize("hasAuthority('category:trash')")
    ApiResponse<Void> restoreCategory(
        @PathVariable UUID id
    ) {
        categoryService.restoreCategory(id);
        return ApiResponse.<Void>builder()
            .code(HttpStatus.OK.value())
            .message("Category restored successfully")
            .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('category:trash')")
    ApiResponse<Void> softDeleteCategory(
        @PathVariable UUID id
    ) {
        categoryService.softDeleteCategory(id);
        return ApiResponse.<Void>builder()
            .code(HttpStatus.OK.value())
            .message("Category soft deleted successfully")
            .build();
    }

    @DeleteMapping("/{id}/hard")
    @PreAuthorize("hasAuthority('category:delete')")
    ApiResponse<Void> hardDeleteCategory(
        @PathVariable UUID id
    ) {
        categoryService.hardDeleteCategory(id);
        return ApiResponse.<Void>builder()
            .code(HttpStatus.OK.value())
            .message("Category deleted successfully")
            .build();
    }

}
