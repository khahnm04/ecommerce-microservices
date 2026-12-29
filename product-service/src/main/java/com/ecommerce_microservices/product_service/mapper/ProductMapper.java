package com.ecommerce_microservices.product_service.mapper;

import com.ecommerce_microservices.product_service.dto.request.CreateProductRequest;
import com.ecommerce_microservices.product_service.dto.request.UpdateProductRequest;
import com.ecommerce_microservices.product_service.dto.response.ProductDetailResponse;
import com.ecommerce_microservices.product_service.dto.response.ProductPageResponse;
import com.ecommerce_microservices.product_service.dto.response.CreateProductResponse;
import com.ecommerce_microservices.product_service.dto.response.UpdateProductResponse;
import com.ecommerce_microservices.product_service.entity.Product;
import com.ecommerce_microservices.product_service.entity.Category;
import com.ecommerce_microservices.product_service.entity.ProductVariant;
import com.ecommerce_microservices.product_service.entity.AttributeValue;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ProductMapper {

    ProductPageResponse toProductPageResponse(Product product);

    // Get product detail
    ProductDetailResponse toProductDetailResponse(Product product);
    ProductDetailResponse.CategoryItem toCategoryItem(Category category);
    ProductDetailResponse.ProductVariantItem toProductVariantItem(ProductVariant productVariant);

    @Mapping(target = "attributeName", source = "attribute.name")
    @Mapping(target = "attributeCode", source = "attribute.code")
    ProductDetailResponse.AttributeValueItem toAttributeValueItem(AttributeValue attributeValue);

    // Create product
    @Mapping(target = "categories", ignore = true)
    @Mapping(target = "productVariants", ignore = true)
    Product toProduct(CreateProductRequest request);

    @Mapping(target = "product", ignore = true)
    @Mapping(target = "attributeValues", ignore = true)
    ProductVariant toProductVariant(CreateProductRequest.ProductVariantItem request);

    CreateProductResponse toCreateProductResponse(Product product);
    CreateProductResponse.CategoryItem toCreateCategoryItem(Category category);
    CreateProductResponse.ProductVariantItem toCreateProductVariantItem(ProductVariant productVariant);

    @Mapping(target = "attributeName", source = "attribute.name")
    @Mapping(target = "attributeCode", source = "attribute.code")
    CreateProductResponse.AttributeValueItem toCreateAttributeValueItem(AttributeValue attributeValue);

    // Update product
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "attributeValues", ignore = true)
    ProductVariant toProductVariant(UpdateProductRequest.ProductVariantItem request);

    @Mapping(target = "categories", ignore = true)
    @Mapping(target = "productVariants", ignore = true)
    void updateProduct(@MappingTarget Product product, UpdateProductRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "attributeValues", ignore = true)
    void updateProductVariant(@MappingTarget ProductVariant productVariant, UpdateProductRequest.ProductVariantItem request);

    UpdateProductResponse toUpdateProductResponse(Product product);
    UpdateProductResponse.CategoryItem toUpdateCategoryItem(Category category);
    UpdateProductResponse.ProductVariantItem toUpdateProductVariantItem(ProductVariant productVariant);

    @Mapping(target = "attributeName", source = "attribute.name")
    @Mapping(target = "attributeCode", source = "attribute.code")
    UpdateProductResponse.AttributeValueItem toUpdateAttributeValueItem(AttributeValue attributeValue);

}
