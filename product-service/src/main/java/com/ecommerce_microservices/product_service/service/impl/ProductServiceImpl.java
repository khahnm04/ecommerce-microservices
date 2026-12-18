package com.ecommerce_microservices.product_service.service.impl;

import com.ecommerce_microservices.product_service.exception.ErrorCode;
import com.ecommerce_microservices.product_service.exception.ProductServiceException;
import com.ecommerce_microservices.product_service.enums.ProductStatus;
import com.ecommerce_microservices.product_service.entity.Category;
import com.ecommerce_microservices.product_service.entity.Product;
import com.ecommerce_microservices.product_service.entity.ProductVariant;
import com.ecommerce_microservices.product_service.entity.AttributeValue;
import com.ecommerce_microservices.product_service.dto.request.ProductSearchRequest;
import com.ecommerce_microservices.product_service.dto.request.CreateProductRequest;
import com.ecommerce_microservices.product_service.dto.response.PageResponse;
import com.ecommerce_microservices.product_service.dto.response.ProductDetailResponse;
import com.ecommerce_microservices.product_service.dto.response.ProductPageResponse;
import com.ecommerce_microservices.product_service.dto.response.CreateProductResponse;
import com.ecommerce_microservices.product_service.mapper.ProductMapper;
import com.ecommerce_microservices.product_service.service.ProductService;
import com.ecommerce_microservices.product_service.repository.ProductRepository;
import com.ecommerce_microservices.product_service.repository.CategoryRepository;
import com.ecommerce_microservices.product_service.repository.AttributeValueRepository;
import com.ecommerce_microservices.product_service.repository.specification.ProductSpecification;
import com.ecommerce_microservices.product_service.util.PageResponseUtil;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.time.Instant;
import java.math.RoundingMode;
import java.math.BigDecimal;
import java.util.Comparator;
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
    @Transactional(readOnly = true)
    public PageResponse<ProductPageResponse> getAllProducts(int page, int size, ProductSearchRequest request) {
        page = PageResponseUtil.normalizePage(page);
        size = PageResponseUtil.normalizeSize(size);
        Sort sort = Sort.by(Product::getCreatedAt).descending();

        Pageable pageable = PageRequest.of(page - 1, size, sort);

        Specification<Product> specification = Specification.allOf(
            ProductSpecification.hasKeyword(request.keyword()),
            ProductSpecification.isDeleted(request.isDeleted()),
            ProductSpecification.dateBetween(request.startDate(), request.endDate()),
            ProductSpecification.hasStatus(request.status()),
            ProductSpecification.hasCategory(request.categoryId()),
            ProductSpecification.priceBetween(request.minPrice(), request.maxPrice()),
            ProductSpecification.inStock(request.inStock())
        );

        Page<Product> productPage = productRepository.findAll(specification, pageable);
        List<ProductPageResponse> productPageResponse = productPage.getContent()
            .stream()
            .map(productMapper::toProductPageResponse)
            .toList();

        return PageResponse.fromPage(productPage, productPageResponse);
    }

    @Override
    @Transactional
    public CreateProductResponse createProduct(CreateProductRequest request) {
        Product product = productMapper.toProduct(request);
        product.setStatus(request.status() == null ? ProductStatus.ACTIVE : request.status());

        List<Category> categories = categoryRepository.findAllById(request.categories());
        categories.forEach(product::addCategory);

        createVariants(product, request.variants());

        product.getVariants().stream()
            .min(Comparator.comparing(ProductVariant::getPriceNew))
            .ifPresent(productVariant -> {
                BigDecimal priceOld = productVariant.getPriceOld();
                BigDecimal priceNew = productVariant.getPriceNew();

                product.setPriceOld(priceOld);
                product.setPriceNew(priceNew);

                if (priceOld.signum() > 0 && priceNew.compareTo(priceOld) < 0) {
                    product.setDiscount(
                        priceOld.subtract(priceNew)
                            .multiply(BigDecimal.valueOf(100))
                            .divide(priceOld, 0, RoundingMode.HALF_UP)
                            .intValue()
                    );
                }
            });

        try {
            Product savedProduct = productRepository.saveAndFlush(product);
            return productMapper.toCreateProductResponse(savedProduct);
        } catch (DataIntegrityViolationException exception) {
            log.warn("Product creation failed, duplicate entry: name={}", product.getName());
            throw new ProductServiceException(ErrorCode.PRODUCT_ALREADY_EXISTS);
        }
    }

    @Override
    @Transactional
    public void restoreProduct(UUID id) {
        Product product = getSoftDeletedProductById(id);
        product.setDeletedAt(null);
    }

    @Override
    @Transactional
    public void softDeleteProduct(UUID id) {
        Product product = getProductById(id);
        product.setDeletedAt(Instant.now());
    }

    @Override
    @Transactional
    public void hardDeleteProduct(UUID id) {
        Product product = getSoftDeletedProductById(id);
        productRepository.delete(product);
    }

    private Product getProductById(UUID id) {
        return productRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(() -> new ProductServiceException(ErrorCode.PRODUCT_NOT_FOUND));
    }

    private Product getSoftDeletedProductById(UUID id) {
        return productRepository.findByIdAndDeletedAtIsNotNull(id)
            .orElseThrow(() -> new ProductServiceException(ErrorCode.PRODUCT_NOT_FOUND));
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

}
