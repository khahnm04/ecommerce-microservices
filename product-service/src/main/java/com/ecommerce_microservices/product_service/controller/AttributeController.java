package com.ecommerce_microservices.product_service.controller;

import com.ecommerce_microservices.product_service.dto.request.AttributeSearchRequest;
import com.ecommerce_microservices.product_service.dto.request.CreateAttributeRequest;
import com.ecommerce_microservices.product_service.dto.request.UpdateAttributeRequest;
import com.ecommerce_microservices.product_service.dto.response.ApiResponse;
import com.ecommerce_microservices.product_service.dto.response.PageResponse;
import com.ecommerce_microservices.product_service.dto.response.AttributeDetailResponse;
import com.ecommerce_microservices.product_service.dto.response.AttributePageResponse;
import com.ecommerce_microservices.product_service.dto.response.CreateAttributeResponse;
import com.ecommerce_microservices.product_service.dto.response.UpdateAttributeResponse;
import com.ecommerce_microservices.product_service.service.AttributeService;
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
@RequestMapping("${api.prefix}/attributes")
@RequiredArgsConstructor
public class AttributeController {

    private final AttributeService attributeService;

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('attribute:view')")
    ApiResponse<AttributeDetailResponse> getAttributeDetailById(
        @PathVariable UUID id
    ) {
        var data = attributeService.getAttributeDetailById(id);
        return ApiResponse.<AttributeDetailResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Attribute details retrieved successfully")
            .data(data)
            .build();
    }

    @GetMapping
    @PreAuthorize("hasAuthority('attribute:view')")
    ApiResponse<PageResponse<AttributePageResponse>> getAllAttributes(
        @RequestParam(required = false, defaultValue = "1") @Min(1) int page,
        @RequestParam(required = false, defaultValue = "10") @Min(1) @Max(100) int size,
        AttributeSearchRequest request
    ) {
        var data = attributeService.getAllAttributes(page, size, request);
        return ApiResponse.<PageResponse<AttributePageResponse>>builder()
            .code(HttpStatus.OK.value())
            .message("Attributes retrieved successfully")
            .data(data)
            .build();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('attribute:create')")
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<CreateAttributeResponse> createAttribute(
        @Valid @RequestBody CreateAttributeRequest request
    ) {
        var data = attributeService.createAttribute(request);
        return ApiResponse.<CreateAttributeResponse>builder()
            .code(HttpStatus.CREATED.value())
            .message("Attribute created successfully")
            .data(data)
            .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('attribute:update')")
    ApiResponse<UpdateAttributeResponse> updateAttribute(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateAttributeRequest request
    ) {
        var data = attributeService.updateAttribute(id, request);
        return ApiResponse.<UpdateAttributeResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Attribute updated successfully")
            .data(data)
            .build();
    }

    @PatchMapping("/{id}/restore")
    @PreAuthorize("hasAuthority('attribute:trash')")
    ApiResponse<Void> restoreAttribute(
        @PathVariable UUID id
    ) {
        attributeService.restoreAttribute(id);
        return ApiResponse.<Void>builder()
            .code(HttpStatus.OK.value())
            .message("Attribute restored successfully")
            .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('attribute:trash')")
    ApiResponse<Void> softDeleteAttribute(
        @PathVariable UUID id
    ) {
        attributeService.softDeleteAttribute(id);
        return ApiResponse.<Void>builder()
            .code(HttpStatus.OK.value())
            .message("Attribute soft deleted successfully")
            .build();
    }

    @DeleteMapping("/{id}/hard")
    @PreAuthorize("hasAuthority('attribute:delete')")
    ApiResponse<Void> hardDeleteAttribute(
        @PathVariable UUID id
    ) {
        attributeService.hardDeleteAttribute(id);
        return ApiResponse.<Void>builder()
            .code(HttpStatus.OK.value())
            .message("Attribute deleted successfully")
            .build();
    }

}
