package com.ecommerce_microservices.product_service.service.impl;

import com.ecommerce_microservices.event.ProductCreatedEvent;
import com.ecommerce_microservices.event.ProductDeletedEvent;
import com.ecommerce_microservices.product_service.exception.ErrorCode;
import com.ecommerce_microservices.product_service.exception.ProductServiceException;
import com.ecommerce_microservices.product_service.enums.ProductStatus;
import com.ecommerce_microservices.product_service.entity.Category;
import com.ecommerce_microservices.product_service.entity.Product;
import com.ecommerce_microservices.product_service.entity.ProductImage;
import com.ecommerce_microservices.product_service.entity.ProductVariant;
import com.ecommerce_microservices.product_service.entity.AttributeValue;
import com.ecommerce_microservices.product_service.dto.request.SearchRequest;
import com.ecommerce_microservices.product_service.dto.request.CreateProductRequest;
import com.ecommerce_microservices.product_service.dto.request.CheckProductStockRequest;
import com.ecommerce_microservices.product_service.dto.response.PageResponse;
import com.ecommerce_microservices.product_service.dto.response.CreateProductResponse;
import com.ecommerce_microservices.product_service.dto.response.ProductDetailResponse;
import com.ecommerce_microservices.product_service.dto.response.ProductStockValidationResponse;
import com.ecommerce_microservices.product_service.mapper.ProductMapper;
import com.ecommerce_microservices.product_service.service.ProductService;
import com.ecommerce_microservices.product_service.repository.ProductRepository;
import com.ecommerce_microservices.product_service.repository.CategoryRepository;
import com.ecommerce_microservices.product_service.repository.AttributeValueRepository;
import com.ecommerce_microservices.product_service.repository.specification.ProductSpecification;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "PRODUCT-SERVICE")
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final AttributeValueRepository attributeValueRepository;

    @Override
    @Transactional(readOnly = true)
    public ProductDetailResponse getProductDetailById(UUID id) {
        Product product = getProductById(id);
        productRepository.findWithVariantsById(id);
        return productMapper.toProductDetailResponse(product);
    }

    @Override
    @Transactional
    public CreateProductResponse createProduct(CreateProductRequest request) {
        Product product = productMapper.toProduct(request);
        product.setStatus(request.status() == null ? ProductStatus.ACTIVE : request.status());

        List<Category> categories = categoryRepository.findAllById(request.categories());
        categories.forEach(product::addCategory);

        createVariants(product, request.variants());

        try {
            product = productRepository.saveAndFlush(product);
        } catch (DataIntegrityViolationException exception) {
            log.warn("Product creation failed, duplicate entry: name={}", product.getName());
            throw new ProductServiceException(ErrorCode.PRODUCT_ALREADY_EXISTS);
        }

        return productMapper.toCreateProductResponse(product);
    }

    private void createVariants(Product product, Set<CreateProductRequest.CreateProductVariantRequest> variantRequests) {
        Set<UUID> attributeValueIds = variantRequests.stream()
            .flatMap(variantRequest -> variantRequest.attributeValues().stream())
            .collect(Collectors.toSet());

        Map<UUID, AttributeValue> valueMap = attributeValueRepository.findAllByIdIn(attributeValueIds)
            .stream()
            .collect(Collectors.toMap(AttributeValue::getId, Function.identity()));

        variantRequests.forEach(variantRequest -> {
            ProductVariant variant = productMapper.toProductVariant(variantRequest);
            variantRequest.attributeValues().forEach(id -> variant.addAttributeValue(valueMap.get(id)));
            product.addVariant(variant);
        });
    }

    private Product getProductById(UUID id) {
        return productRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(() -> new ProductServiceException(ErrorCode.PRODUCT_NOT_FOUND));
    }

    private Product getSoftDeletedProductById(UUID id) {
        return productRepository.findByIdAndDeletedAtIsNotNull(id)
            .orElseThrow(() -> new ProductServiceException(ErrorCode.PRODUCT_NOT_FOUND));
    }

}
