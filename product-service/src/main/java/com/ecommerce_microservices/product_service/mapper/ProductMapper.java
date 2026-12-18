package com.ecommerce_microservices.product_service.mapper;

import com.ecommerce_microservices.product_service.dto.request.CreateProductRequest;
import com.ecommerce_microservices.product_service.dto.request.UpdateCategoryRequest;
import com.ecommerce_microservices.product_service.dto.response.ProductDetailResponse;
import com.ecommerce_microservices.product_service.dto.response.ProductPageResponse;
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

    ProductPageResponse toProductPageResponse(Product product);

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
                .attributeValues(variant.getAttributeValues().stream()
                    .map(value -> CreateProductResponse.AttributeValueItem.builder()
                        .id(value.getId())
                        .attributeName(value.getAttribute().getName())
                        .attributeCode(value.getAttribute().getCode())
                        .label(value.getLabel())
                        .value(value.getValue())
                        .build())
                    .collect(Collectors.toSet()))
                .build())
            .collect(Collectors.toSet());

        return toBaseCreateProductResponse(product).toBuilder()
            .categories(categories)
            .variants(variants)
            .build();
    }

    @Mapping(target = "categories", ignore = true)
    @Mapping(target = "variants", ignore = true)
    ProductDetailResponse toBaseProductDetailResponse(Product product);

    default ProductDetailResponse toProductDetailResponse(Product product) {
        Set<ProductDetailResponse.CategoryItem> categories = product.getCategories().stream()
            .map(category -> ProductDetailResponse.CategoryItem.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .build())
            .collect(Collectors.toSet());

        Set<ProductDetailResponse.ProductVariantItem> variants = product.getVariants().stream()
            .map(variant -> ProductDetailResponse.ProductVariantItem.builder()
                .id(variant.getId())
                .sku(variant.getSku())
                .avatar(variant.getAvatar())
                .priceOld(variant.getPriceOld())
                .priceNew(variant.getPriceNew())
                .stock(variant.getStock())
                .status(variant.isStatus())
                .attributeValues(variant.getAttributeValues().stream()
                    .map(attributeValue -> ProductDetailResponse.ProductVariantItem.AttributeValueItem.builder()
                        .id(attributeValue.getId())
                        .attributeName(attributeValue.getAttribute().getName())
                        .attributeCode(attributeValue.getAttribute().getCode())
                        .label(attributeValue.getLabel())
                        .value(attributeValue.getValue())
                        .build())
                    .collect(Collectors.toSet()))
                .build())
            .collect(Collectors.toSet());

        Set<ProductDetailResponse.AttributeItem> attributes = product.getVariants().stream()
            .flatMap(variant -> variant.getAttributeValues().stream())
            .distinct()
            .collect(Collectors.groupingBy(AttributeValue::getAttribute))
            .entrySet().stream()
            .map(entry -> ProductDetailResponse.AttributeItem.builder()
                .id(entry.getKey().getId())
                .name(entry.getKey().getName())
                .code(entry.getKey().getCode())
                .description(entry.getKey().getDescription())
                .attributeValues(entry.getValue().stream()
                    .map(value -> ProductDetailResponse.AttributeItem.AttributeValueItem.builder()
                        .id(value.getId())
                        .label(value.getLabel())
                        .value(value.getValue())
                        .build())
                    .collect(Collectors.toSet()))
                .build())
            .collect(Collectors.toSet());

        return toBaseProductDetailResponse(product).toBuilder()
            .categories(categories)
            .variants(variants)
            .attributes(attributes)
            .build();
    }

}
