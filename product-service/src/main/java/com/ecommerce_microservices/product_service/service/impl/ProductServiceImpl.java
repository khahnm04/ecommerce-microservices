package com.ecommerce_microservices.product_service.service.impl;

import com.ecommerce_microservices.event.ProductVariantCreatedEvent;
import com.ecommerce_microservices.event.ProductVariantUpdatedEvent;
import com.ecommerce_microservices.product_service.messaging.producer.ProductEventProducer;
import com.ecommerce_microservices.product_service.exception.ErrorCode;
import com.ecommerce_microservices.product_service.exception.ProductServiceException;
import com.ecommerce_microservices.product_service.enums.ProductStatus;
import com.ecommerce_microservices.product_service.entity.Category;
import com.ecommerce_microservices.product_service.entity.Product;
import com.ecommerce_microservices.product_service.entity.ProductVariant;
import com.ecommerce_microservices.product_service.entity.AttributeValue;
import com.ecommerce_microservices.product_service.dto.request.ProductSearchRequest;
import com.ecommerce_microservices.product_service.dto.request.CreateProductRequest;
import com.ecommerce_microservices.product_service.dto.request.UpdateProductRequest;
import com.ecommerce_microservices.product_service.dto.request.DeductStockQuantityRequest;
import com.ecommerce_microservices.product_service.dto.response.PageResponse;
import com.ecommerce_microservices.product_service.dto.response.ProductDetailResponse;
import com.ecommerce_microservices.product_service.dto.response.ProductPageResponse;
import com.ecommerce_microservices.product_service.dto.response.CreateProductResponse;
import com.ecommerce_microservices.product_service.dto.response.UpdateProductResponse;
import com.ecommerce_microservices.product_service.dto.response.ProductVariantResponse;
import com.ecommerce_microservices.product_service.mapper.ProductMapper;
import com.ecommerce_microservices.product_service.service.ProductService;
import com.ecommerce_microservices.product_service.repository.ProductRepository;
import com.ecommerce_microservices.product_service.repository.ProductVariantRepository;
import com.ecommerce_microservices.product_service.repository.CategoryRepository;
import com.ecommerce_microservices.product_service.repository.AttributeValueRepository;
import com.ecommerce_microservices.product_service.repository.specification.ProductSpecification;
import com.ecommerce_microservices.product_service.util.PageResponseUtil;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.ecommerce_microservices.product_service.constant.PermissionConstant.PRODUCT_CREATE;
import static com.ecommerce_microservices.product_service.constant.PermissionConstant.PRODUCT_UPDATE;
import static com.ecommerce_microservices.product_service.constant.PermissionConstant.PRODUCT_TRASH;
import static com.ecommerce_microservices.product_service.constant.PermissionConstant.PRODUCT_DELETE;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "PRODUCT-SERVICE")
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final CategoryRepository categoryRepository;
    private final AttributeValueRepository attributeValueRepository;
    private final ProductEventProducer productEventProducer;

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
    @Transactional(readOnly = true)
    public List<ProductVariantResponse> getProductVariantsByIds(Set<UUID> productVariantIds) {
        List<ProductVariant> productVariants = productVariantRepository.findAllByIdIn(productVariantIds);
        return productVariants.stream()
            .map(productVariant -> {
                Product product = productVariant.getProduct();
                return ProductVariantResponse.builder()
                    .productId(product.getId())
                    .productVariantId(productVariant.getId())
                    .productVariantName(product.getName())
                    .productVariantAvatar(productVariant.getAvatar())
                    .productVariantSku(productVariant.getSku())
                    .price(productVariant.getPriceNew())
                    .quantity(productVariant.getStockQuantity())
                    .build();
            })
            .toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + PRODUCT_CREATE + "')")
    public CreateProductResponse createProduct(CreateProductRequest request) {
        Product product = productMapper.toProduct(request);
        product.setStatus(request.status() == null ? ProductStatus.ACTIVE : request.status());

        List<Category> categories = categoryRepository.findAllById(request.categories());
        categories.forEach(product::addCategory);

        createProductVariants(product, request.productVariants());
        syncPriceAndDiscount(product);

        try {
            product = productRepository.saveAndFlush(product);
        } catch (DataIntegrityViolationException exception) {
            log.warn("Product creation failed, duplicate entry: name={}", product.getName());
            throw new ProductServiceException(ErrorCode.PRODUCT_ALREADY_EXISTS);
        }

        Map<String, Integer> stockQuantityBySkuMap = request.productVariants().stream()
            .collect(Collectors.toMap(
                productVariantItem -> productVariantItem.sku().trim(),
                CreateProductRequest.ProductVariantItem::stockQuantity
            ));

        ProductVariantCreatedEvent productVariantCreatedEvent = ProductVariantCreatedEvent.builder()
            .productId(product.getId())
            .items(product.getProductVariants().stream()
                .map(productVariant -> ProductVariantCreatedEvent.ProductVariantItemEvent.builder()
                    .productVariantId(productVariant.getId())
                    .stockQuantity(stockQuantityBySkuMap.get(productVariant.getSku().trim()))
                    .build())
                .toList())
            .build();

        productEventProducer.sendProductVariantCreated(productVariantCreatedEvent);

        log.info("Product created successfully, productId={}", product.getId());
        return productMapper.toCreateProductResponse(product);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + PRODUCT_UPDATE + "')")
    public UpdateProductResponse updateProduct(UUID id, UpdateProductRequest request) {
        Product product = getProductById(id);
        productRepository.findWithVariantsById(id);
        productMapper.updateProduct(product, request);

        List<Category> categories = categoryRepository.findAllById(request.categories());
        product.getCategories().retainAll(categories);
        product.getCategories().addAll(categories);

        Set<UUID> oldProductVariantIds = product.getProductVariants().stream()
            .map(ProductVariant::getId)
            .collect(Collectors.toSet());

        updateProductVariants(product, request.productVariants());
        syncPriceAndDiscount(product);

        try {
            product = productRepository.saveAndFlush(product);
        } catch (DataIntegrityViolationException exception) {
            log.warn("Product update failed, duplicate entry: name={}", product.getName());
            throw new ProductServiceException(ErrorCode.PRODUCT_ALREADY_EXISTS);
        }

        Map<String, Integer> stockQuantityBySkuMap = request.productVariants().stream()
            .collect(Collectors.toMap(
                productVariantItem -> productVariantItem.sku().trim(),
                UpdateProductRequest.ProductVariantItem::stockQuantity
            ));

        Map<Boolean, List<ProductVariant>> productVariants = product.getProductVariants().stream()
            .filter(productVariant -> productVariant.getDeletedAt() == null)
            .collect(Collectors.partitioningBy(productVariant -> !oldProductVariantIds.contains(productVariant.getId())));

        if (!productVariants.get(true).isEmpty()) {
            productEventProducer.sendProductVariantCreated(ProductVariantCreatedEvent.builder()
                .productId(product.getId())
                .items(productVariants.get(true).stream()
                    .map(productVariant -> ProductVariantCreatedEvent.ProductVariantItemEvent.builder()
                        .productVariantId(productVariant.getId())
                        .stockQuantity(stockQuantityBySkuMap.get(productVariant.getSku().trim()))
                        .build())
                    .toList())
                .build());
        }

        if (!productVariants.get(false).isEmpty()) {
            productEventProducer.sendProductVariantUpdated(ProductVariantUpdatedEvent.builder()
                .productId(product.getId())
                .items(productVariants.get(false).stream()
                    .map(productVariant -> ProductVariantUpdatedEvent.ProductVariantItemEvent.builder()
                        .productVariantId(productVariant.getId())
                        .stockQuantity(stockQuantityBySkuMap.get(productVariant.getSku().trim()))
                        .build())
                    .toList())
                .build());
        }

        log.info("Product updated successfully, productId={}", product.getId());
        return productMapper.toUpdateProductResponse(product);
    }

    @Override
    @Transactional
    public void deductStockQuantity(DeductStockQuantityRequest request) {
        request.items().forEach(item -> {
            int result = productVariantRepository.deductStockQuantity(
                item.productVariantId(),
                item.quantity()
            );
            if(result == 0) {
                log.error("Failed to deduct stock quantity for order item: {}", item);
                throw new ProductServiceException(ErrorCode.INSUFFICIENT_STOCK);
            }
        });
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + PRODUCT_TRASH + "')")
    public void restoreProduct(UUID id) {
        Product product = getSoftDeletedProductById(id);
        product.setDeletedAt(null);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + PRODUCT_TRASH + "')")
    public void softDeleteProduct(UUID id) {
        Product product = getProductById(id);
        product.setDeletedAt(Instant.now());
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('" + PRODUCT_DELETE + "')")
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

    private void createProductVariants(Product product, List<CreateProductRequest.ProductVariantItem> productVariantItems) {
        Set<String> skus = new HashSet<>();
        productVariantItems.forEach(variantRequest -> {
            if (!skus.add(variantRequest.sku().trim())) {
                throw new ProductServiceException(ErrorCode.SKU_DUPLICATED);
            }
        });

        Set<UUID> attributeValueIds = productVariantItems.stream()
            .flatMap(variantRequest -> variantRequest.attributeValues().stream())
            .collect(Collectors.toSet());

        Map<UUID, AttributeValue> valueMap = attributeValueRepository.findAllByIdIn(attributeValueIds)
            .stream()
            .collect(Collectors.toMap(AttributeValue::getId, Function.identity()));

        productVariantItems.forEach(variantRequest -> {
            ProductVariant variant = productMapper.toProductVariant(variantRequest);
            variantRequest.attributeValues().forEach(id -> variant.addAttributeValue(valueMap.get(id)));
            product.addVariant(variant);
        });
    }

    private void updateProductVariants(Product product, List<UpdateProductRequest.ProductVariantItem> productVariantItems) {
        Set<String> skus = new HashSet<>();
        productVariantItems.forEach(variantRequest -> {
            if (!skus.add(variantRequest.sku().trim())) {
                throw new ProductServiceException(ErrorCode.SKU_DUPLICATED);
            }
        });

        Map<UUID, ProductVariant> existingVariants = product.getProductVariants().stream()
            .filter(variant -> variant.getDeletedAt() == null)
            .collect(Collectors.toMap(ProductVariant::getId, Function.identity()));

        Set<UUID> attributeValueIds = productVariantItems.stream()
            .flatMap(productVariantItem -> productVariantItem.attributeValues().stream())
            .collect(Collectors.toSet());

        Map<UUID, AttributeValue> attributeValueMap = attributeValueRepository.findAllByIdIn(attributeValueIds)
            .stream()
            .collect(Collectors.toMap(AttributeValue::getId, Function.identity()));

        Set<UUID> variantIds = new HashSet<>();
        productVariantItems.forEach(productVariantItem -> {
            Set<AttributeValue> newAttributeValues = productVariantItem.attributeValues().stream()
                .map(attributeValueMap::get)
                .collect(Collectors.toSet());

            if (productVariantItem.id() == null) {
                ProductVariant variant = productMapper.toProductVariant(productVariantItem);
                newAttributeValues.forEach(variant::addAttributeValue);
                product.addVariant(variant);
            } else {
                ProductVariant variant = existingVariants.get(productVariantItem.id());
                productMapper.updateProductVariant(variant, productVariantItem);

                variant.getAttributeValues().retainAll(newAttributeValues);
                variant.getAttributeValues().addAll(newAttributeValues);

                variantIds.add(variant.getId());
            }
        });

        existingVariants.values().forEach(variant -> {
            if (!variantIds.contains(variant.getId())) {
                product.removeVariant(variant);
            }
        });
    }

    private void syncPriceAndDiscount(Product product) {
        product.getProductVariants().stream()
            .min(Comparator.comparing(ProductVariant::getPriceNew))
            .ifPresent(productVariant -> {
                BigDecimal priceOld = productVariant.getPriceOld();
                BigDecimal priceNew = productVariant.getPriceNew();

                product.setPriceOld(priceOld);
                product.setPriceNew(priceNew);

                if (priceOld.signum() <= 0 || priceNew.compareTo(priceOld) >= 0) {
                    product.setDiscount(0);
                } else {
                    product.setDiscount(
                        priceOld.subtract(priceNew)
                            .multiply(BigDecimal.valueOf(100))
                            .divide(priceOld, 0, RoundingMode.HALF_UP)
                            .intValue()
                    );
                }
            });
    }

}
