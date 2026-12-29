package com.ecommerce_microservices.product_service.mapper;

import com.ecommerce_microservices.product_service.entity.Category;
import com.ecommerce_microservices.product_service.dto.request.CreateCategoryRequest;
import com.ecommerce_microservices.product_service.dto.request.UpdateCategoryRequest;
import com.ecommerce_microservices.product_service.dto.response.CategoryDetailResponse;
import com.ecommerce_microservices.product_service.dto.response.CategoryPageResponse;
import com.ecommerce_microservices.product_service.dto.response.CreateCategoryResponse;
import com.ecommerce_microservices.product_service.dto.response.UpdateCategoryResponse;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CategoryMapper {

    @Mapping(target = "parentId", source = "parent.id")
    CategoryDetailResponse toCategoryDetailResponse(Category category);

    @Mapping(target = "parentId", source = "parent.id")
    CategoryPageResponse toCategoryPageResponse(Category category);

    // Create category
    Category toCategory(CreateCategoryRequest request);

    @Mapping(target = "parentId", source = "parent.id")
    CreateCategoryResponse toCreateCategoryResponse(Category category);

    // Update category
    void updateCategory(@MappingTarget Category category, UpdateCategoryRequest request);

    @Mapping(target = "parentId", source = "parent.id")
    UpdateCategoryResponse toUpdateCategoryResponse(Category category);

}
