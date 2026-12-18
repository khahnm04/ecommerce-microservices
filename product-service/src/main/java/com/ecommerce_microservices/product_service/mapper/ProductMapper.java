package com.ecommerce_microservices.product_service.mapper;

import com.ecommerce_microservices.product_service.dto.request.CreateProductRequest;
import com.ecommerce_microservices.product_service.dto.request.UpdateCategoryRequest;
import com.ecommerce_microservices.product_service.dto.response.CategoryDetailResponse;
import com.ecommerce_microservices.product_service.dto.response.CategoryPageResponse;
import com.ecommerce_microservices.product_service.dto.response.CreateProductResponse;
import com.ecommerce_microservices.product_service.dto.response.UpdateCategoryResponse;
import com.ecommerce_microservices.product_service.entity.AttributeValue;
import com.ecommerce_microservices.product_service.entity.Product;
import com.ecommerce_microservices.product_service.entity.ProductVariant;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ProductMapper {

    @Mapping(target = "categories", ignore = true)
    @Mapping(target = "variants", ignore = true)
    Product toProduct(CreateProductRequest request);

    @Mapping(target = "product", ignore = true)
    @Mapping(target = "attributeValues", ignore = true)
    ProductVariant toProductVariant(CreateProductRequest.CreateProductVariantRequest request);

    @Mapping(target = "categories", ignore = true)
    @Mapping(target = "variants", ignore = true)
    CreateProductResponse toBaseCreateProductResponse(Product product);

    default CreateProductResponse toCreateProductResponse(Product product) {
        Set<CreateProductResponse.CategoryItem> categories = product.getCategories().stream()
            .map(category -> CreateProductResponse.CategoryItem.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .build())
            .collect(Collectors.toSet());

        Set<CreateProductResponse.ProductVariantItem> variants = product.getVariants().stream()
            .map(variant -> CreateProductResponse.ProductVariantItem.builder()
                .id(variant.getId())
                .sku(variant.getSku())
                .avatar(variant.getAvatar())
                .priceOld(variant.getPriceOld())
                .priceNew(variant.getPriceNew())
                .stock(variant.getStock())
                .status(variant.isStatus())
                .values(variant.getAttributeValues().stream()
                    .map(AttributeValue::getId)
                    .collect(Collectors.toSet()))
                .build())
            .collect(Collectors.toSet());

        return toBaseCreateProductResponse(product).toBuilder()
            .categories(categories)
            .variants(variants)
            .build();
    }

}
