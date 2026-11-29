package com.ecommerce_microservices.search_service.controller;

import com.ecommerce_microservices.search_service.document.ProductDocument;
import com.ecommerce_microservices.search_service.dto.request.SearchRequest;
import com.ecommerce_microservices.search_service.dto.response.ApiResponse;
import com.ecommerce_microservices.search_service.dto.response.PageResponse;
import com.ecommerce_microservices.search_service.dto.response.AggregationResponse;
import com.ecommerce_microservices.search_service.service.ProductDocumentService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/search")
public class ProductDocumentController {

    private final ProductDocumentService productDocumentService;

    @GetMapping("/products")
    ApiResponse<PageResponse<ProductDocument>> searchProducts(
        @RequestParam(required = false, defaultValue = "1") int page,
        @RequestParam(required = false, defaultValue = "20") int size,
        @RequestParam(required = false) String categoryId,
        @RequestParam(required = false) String name,
        @RequestParam(required = false) String description,
        @RequestParam(required = false) Double minPrice,
        @RequestParam(required = false) Double maxPrice,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) Boolean inStock
    ) {
        SearchRequest request = new SearchRequest(
            categoryId,
            name,
            description,
            minPrice,
            maxPrice,
            status,
            inStock
        );

        var data = productDocumentService.getAllWithSearch(page, size, request);
        return ApiResponse.<PageResponse<ProductDocument>>builder()
            .code(HttpStatus.OK.value())
            .message("Products retrieved successfully")
            .data(data)
            .build();
    }

    @GetMapping("/products/aggregations")
    ApiResponse<AggregationResponse> getAggregations(
        @RequestParam(required = false) String categoryId,
        @RequestParam(required = false) String name,
        @RequestParam(required = false) String description,
        @RequestParam(required = false) Double minPrice,
        @RequestParam(required = false) Double maxPrice,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) Boolean inStock
    ) {
        SearchRequest request = new SearchRequest(
            categoryId,
            name,
            description,
            minPrice,
            maxPrice,
            status,
            inStock
        );

        var data = productDocumentService.getAggregations(request);
        return ApiResponse.<AggregationResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Aggregations retrieved successfully")
            .data(data)
            .build();
    }

}
