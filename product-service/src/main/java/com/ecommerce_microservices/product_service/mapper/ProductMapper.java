package com.ecommerce_microservices.product_service.mapper;

import com.ecommerce_microservices.product_service.dto.request.CreateProductRequest;
import com.ecommerce_microservices.product_service.dto.request.UpdateProductRequest;
import com.ecommerce_microservices.product_service.dto.response.ProductDetailResponse;
import com.ecommerce_microservices.product_service.dto.response.ProductPageResponse;
import com.ecommerce_microservices.product_service.dto.response.CreateProductResponse;
import com.ecommerce_microservices.product_service.dto.response.UpdateProductResponse;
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

    // create
    @Mapping(target = "categories", ignore = true)
    @Mapping(target = "variants", ignore = true)
    Product toProduct(CreateProductRequest request);

    @Mapping(target = "product", ignore = true)
    @Mapping(target = "attributeValues", ignore = true)
    ProductVariant toProductVariant(CreateProductRequest.CreateVariantItem request);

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
                .stockQuantity(variant.getStockQuantity())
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

    // update
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "attributeValues", ignore = true)
    ProductVariant toProductVariant(UpdateProductRequest.UpdateVariantItem request);

    @Mapping(target = "categories", ignore = true)
    @Mapping(target = "variants", ignore = true)
    void updateProduct(@MappingTarget Product product, UpdateProductRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "attributeValues", ignore = true)
    void updateProductVariant(@MappingTarget ProductVariant variant, UpdateProductRequest.UpdateVariantItem request);

    @Mapping(target = "categories", ignore = true)
    @Mapping(target = "variants", ignore = true)
    UpdateProductResponse toBaseUpdateProductResponse(Product product);

    default UpdateProductResponse toUpdateProductResponse(Product product) {
        Set<UpdateProductResponse.CategoryItem> categories = product.getCategories().stream()
            .map(category -> UpdateProductResponse.CategoryItem.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .build())
            .collect(Collectors.toSet());

        Set<UpdateProductResponse.ProductVariantItem> variants = product.getVariants().stream()
            .map(variant -> UpdateProductResponse.ProductVariantItem.builder()
                .id(variant.getId())
                .sku(variant.getSku())
                .avatar(variant.getAvatar())
                .priceOld(variant.getPriceOld())
                .priceNew(variant.getPriceNew())
                .stockQuantity(variant.getStockQuantity())
                .status(variant.isStatus())
                .attributeValues(variant.getAttributeValues().stream()
                    .map(value -> UpdateProductResponse.AttributeValueItem.builder()
                        .id(value.getId())
                        .attributeName(value.getAttribute().getName())
                        .attributeCode(value.getAttribute().getCode())
                        .label(value.getLabel())
                        .value(value.getValue())
                        .build())
                    .collect(Collectors.toSet()))
                .build())
            .collect(Collectors.toSet());

        return toBaseUpdateProductResponse(product).toBuilder()
            .categories(categories)
            .variants(variants)
            .build();
    }

    // get product
    ProductPageResponse toProductPageResponse(Product product);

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
                .stockQuantity(variant.getStockQuantity())
                .status(variant.isStatus())
                .attributeValues(variant.getAttributeValues().stream()
                    .map(attributeValue -> ProductDetailResponse.AttributeValueItem.builder()
                        .id(attributeValue.getId())
                        .attributeName(attributeValue.getAttribute().getName())
                        .attributeCode(attributeValue.getAttribute().getCode())
                        .label(attributeValue.getLabel())
                        .value(attributeValue.getValue())
                        .build())
                    .collect(Collectors.toSet()))
                .build())
            .collect(Collectors.toSet());

        return toBaseProductDetailResponse(product).toBuilder()
            .categories(categories)
            .variants(variants)
            .build();
    }

}
