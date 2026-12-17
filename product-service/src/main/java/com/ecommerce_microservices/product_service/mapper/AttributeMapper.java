package com.ecommerce_microservices.product_service.mapper;

import com.ecommerce_microservices.product_service.dto.request.CreateAttributeRequest;
import com.ecommerce_microservices.product_service.dto.request.CreateAttributeRequest.CreateAttributeValueRequest;
import com.ecommerce_microservices.product_service.dto.request.UpdateAttributeRequest;
import com.ecommerce_microservices.product_service.dto.response.AttributeDetailResponse;
import com.ecommerce_microservices.product_service.dto.response.AttributePageResponse;
import com.ecommerce_microservices.product_service.dto.response.CreateAttributeResponse;
import com.ecommerce_microservices.product_service.dto.response.UpdateAttributeResponse;
import com.ecommerce_microservices.product_service.entity.Attribute;
import com.ecommerce_microservices.product_service.entity.AttributeValue;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AttributeMapper {

    AttributeDetailResponse toAttributeDetailResponse(Attribute attribute);

    AttributeDetailResponse.AttributeValueDetailResponse toAttributeValueDetailResponse(AttributeValue attributeValue);

    AttributePageResponse toAttributePageResponse(Attribute attribute);

    @Mapping(target = "attributeValues", ignore = true)
    Attribute toAttribute(CreateAttributeRequest request);

    AttributeValue toAttributeValue(CreateAttributeValueRequest request);

    CreateAttributeResponse toCreateAttributeResponse(Attribute attribute);

    CreateAttributeResponse.CreateAttributeValueResponse toCreateAttributeValueResponse(AttributeValue attributeValue);

    @Mapping(target = "attributeValues", ignore = true)
    void updateAttribute(@MappingTarget Attribute attribute, UpdateAttributeRequest request);

    UpdateAttributeResponse toUpdateAttributeResponse(Attribute attribute);

    UpdateAttributeResponse.UpdateAttributeValueResponse toUpdateAttributeValueResponse(AttributeValue attributeValue);

}
