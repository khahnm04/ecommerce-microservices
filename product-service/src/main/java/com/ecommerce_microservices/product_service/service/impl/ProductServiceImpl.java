package com.ecommerce_microservices.product_service.service.impl;

import com.ecommerce_microservices.event.ProductCreatedEvent;
import com.ecommerce_microservices.event.ProductDeletedEvent;
import com.ecommerce_microservices.product_service.exception.ErrorCode;
import com.ecommerce_microservices.product_service.exception.ProductServiceException;
import com.ecommerce_microservices.product_service.enums.ProductStatus;
import com.ecommerce_microservices.product_service.entity.Category;
import com.ecommerce_microservices.product_service.entity.Product;
import com.ecommerce_microservices.product_service.entity.ProductImage;
import com.ecommerce_microservices.product_service.dto.request.SearchRequest;
import com.ecommerce_microservices.product_service.dto.request.CreateProductRequest;
import com.ecommerce_microservices.product_service.dto.request.CheckProductStockRequest;
import com.ecommerce_microservices.product_service.dto.response.PageResponse;
import com.ecommerce_microservices.product_service.dto.response.CreateProductResponse;
import com.ecommerce_microservices.product_service.dto.response.ProductDetailResponse;
import com.ecommerce_microservices.product_service.dto.response.ProductStockValidationResponse;
import com.ecommerce_microservices.product_service.service.ProductService;
import com.ecommerce_microservices.product_service.repository.CategoryRepository;
import com.ecommerce_microservices.product_service.repository.ProductRepository;
import com.ecommerce_microservices.product_service.repository.specification.ProductSpecification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "PRODUCT-SERVICE")
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @PreAuthorize("hasAnyAuthority('SELLER','ADMIN')")
    @Override
    public CreateProductResponse createProduct(String sellerId, CreateProductRequest request) {
//        Category category = categoryRepository.findById(request.categoryId())
//            .orElseThrow(() -> new ProductServiceException(ErrorCode.CATEGORY_NOT_FOUND));
//
//        // Create product
//        Product product = Product.builder()
//            .sellerId(sellerId)
//            .name(request.name())
//            .description(request.description())
//            .price(request.price())
//            .quantity(request.quantity())
//            .images(request.images())
//            .status(request.status())
//            .category(category)
//            .build();
//
//        productRepository.save(product);
//        log.info("Product created successfully");
//
//        // Publish ProductCreatedEvent
//        ProductCreatedEvent event = ProductCreatedEvent.builder()
//            .id(product.getId())
//            .name(product.getName())
//            .description(product.getDescription())
//            .price(product.getPrice().doubleValue())
//            .categoryId(category.getId())
//            .categoryName(category.getName())
//            .thumbnail(product.getImages().stream()
//                .filter(ProductImage::getIsPrimary)
//                .map(ProductImage::getUrl)
//                .findFirst()
//                .orElse(""))
//            .status(product.getStatus().name())
//            .inStock(product.getQuantity() > 0)
//            .createdAt(product.getCreatedAt())
//            .build();
//
//        kafkaTemplate.send("product-events", product.getId(), event);
//
//        return CreateProductResponse.builder()
//            .id(product.getId())
//            .name(product.getName())
//            .description(product.getDescription())
//            .price(product.getPrice())
//            .quantity(product.getQuantity())
//            .images(product.getImages())
//            .status(product.getStatus())
//            .createdAt(product.getCreatedAt())
//            .build();

        return null;
    }

    @Override
    public PageResponse<ProductDetailResponse> getAllProducts(int page, int size, SearchRequest request) {
//        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.ASC, "name"));
//
//        Specification<Product> specification = Specification.allOf(
//            ProductSpecification.hasName(request.name()),
//            ProductSpecification.hasPrice(request.minPrice(), request.maxPrice()),
//            ProductSpecification.hasStatus(request.status()),
//            ProductSpecification.inStock(request.inStock()),
//            ProductSpecification.hasCategory(request.categoryId())
//        );
//
//        Page<Product> productPage = productRepository.findAll(specification, pageable);
//
//        List<Product> products = productPage.getContent();
//
//        List<ProductDetailResponse> responses = products.stream()
//            .map(product -> ProductDetailResponse.builder()
//                .id(product.getId())
//                .name(product.getName())
//                .description(product.getDescription())
//                .price(product.getPrice())
//                .quantity(product.getQuantity())
//                .images(product.getImages())
//                .status(product.getStatus())
//                .createdAt(product.getCreatedAt())
//                .build())
//            .toList();
//
//        return PageResponse.<ProductDetailResponse>builder()
//            .currentPage(page)
//            .pageSize(pageable.getPageSize())
//            .totalPages(productPage.getTotalPages())
//            .totalElements(productPage.getTotalElements())
//            .content(responses)
//            .build();

        return null;
    }

    @Override
    public ProductDetailResponse getProductById(String id) {
//        return productRepository.findById(id)
//            .map(product -> ProductDetailResponse.builder()
//                .id(product.getId())
//                .name(product.getName())
//                .description(product.getDescription())
//                .price(product.getPrice())
//                .quantity(product.getQuantity())
//                .images(product.getImages())
//                .status(product.getStatus())
//                .createdAt(product.getCreatedAt())
//                .build())
//            .orElseThrow(() -> new ProductServiceException(ErrorCode.PRODUCT_NOT_FOUND));

        return null;
    }

    @PreAuthorize("hasAnyAuthority('SELLER','ADMIN')")
    @Override
    public void deleteProduct(String id) {
//        Product product = productRepository.findById(id)
//            .orElseThrow(() -> new ProductServiceException(ErrorCode.PRODUCT_NOT_FOUND));
//
//        // Check authorization
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        if(authentication == null) {
//            throw new ProductServiceException(ErrorCode.UNAUTHORIZED);
//        }
//        String userId = authentication.getName();
//
//        if (!product.getSellerId().equals(userId)) {
//            Set<String> authorities = authentication.getAuthorities()
//                .stream().map(GrantedAuthority::getAuthority)
//                .collect(Collectors.toSet());
//
//            if(!authorities.contains("ADMIN")) {
//                throw new ProductServiceException(ErrorCode.PRODUCT_ACCESS_DENIED);
//            }
//        }
//
//        productRepository.delete(product);
//
//        // Publish ProductDeletedEvent
//        ProductDeletedEvent event = ProductDeletedEvent.builder()
//            .id(product.getId())
//            .build();
//
//        kafkaTemplate.send("product-events", product.getId(), event);
//        log.info("Product deleted successfully");

        return;
    }

    @Override
    public List<ProductStockValidationResponse> validateProductStock(CheckProductStockRequest request) {
//        List<String> productIds = request.items().stream()
//            .map(CheckProductStockRequest.ProductStockItem::productId)
//            .toList();
//
//        List<Product> products = productRepository.findAllById(productIds);
//
//        Map<String, Product> productMap = products.stream()
//            .collect(Collectors.toMap(Product::getId, product -> product));
//
//        return request.items().stream().map(item -> {
//            Product product = productMap.get(item.productId());
//
//            if (product == null) {
//                return ProductStockValidationResponse.builder()
//                    .productId(item.productId())
//                    .stockQuantity(0)
//                    .isAvailable(false)
//                    .build();
//            }
//
//            Boolean isAvailable = ProductStatus.ACTIVE == product.getStatus()
//                && product.getQuantity() != null
//                && product.getQuantity() >= item.quantity();
//
//            String productThumbnail = extractThumbnail(product.getImages());
//
//            return ProductStockValidationResponse.builder()
//                .productId(item.productId())
//                .productName(product.getName())
//                .productThumbnail(productThumbnail)
//                .price(product.getPrice())
//                .stockQuantity(product.getQuantity())
//                .isAvailable(isAvailable)
//                .build();
//        }).toList();

        return null;
    }

    private String extractThumbnail(List<ProductImage> images) {
//        if (images == null || images.isEmpty()) {
//            return null;
//        }
//        return images.stream()
//            .filter(img -> Boolean.TRUE.equals(img.getIsPrimary()))
//            .map(ProductImage::getUrl)
//            .findFirst()
//            .orElse(null);
        return "";
    }

}
