package com.ecommerce_microservices.product_service.service;

import com.ecommerce_microservices.product_service.dto.request.AttributeSearchRequest;
import com.ecommerce_microservices.product_service.dto.request.CreateAttributeRequest;
import com.ecommerce_microservices.product_service.dto.request.UpdateAttributeRequest;
import com.ecommerce_microservices.product_service.dto.response.PageResponse;
import com.ecommerce_microservices.product_service.dto.response.AttributeDetailResponse;
import com.ecommerce_microservices.product_service.dto.response.AttributePageResponse;
import com.ecommerce_microservices.product_service.dto.response.CreateAttributeResponse;
import com.ecommerce_microservices.product_service.dto.response.UpdateAttributeResponse;
import java.util.UUID;

public interface AttributeService {

    AttributeDetailResponse getAttributeDetailById(UUID id);

    PageResponse<AttributePageResponse> getAllAttributes(int page, int size, AttributeSearchRequest request);

    CreateAttributeResponse createAttribute(CreateAttributeRequest request);

    UpdateAttributeResponse updateAttribute(UUID id, UpdateAttributeRequest request);

    void restoreAttribute(UUID id);

    void softDeleteAttribute(UUID id);

    void hardDeleteAttribute(UUID id);

}
