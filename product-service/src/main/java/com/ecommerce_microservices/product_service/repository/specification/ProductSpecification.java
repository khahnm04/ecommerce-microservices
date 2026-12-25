package com.ecommerce_microservices.product_service.repository.specification;

import com.ecommerce_microservices.product_service.entity.ProductVariant;
import com.ecommerce_microservices.product_service.enums.ProductStatus;
import com.ecommerce_microservices.product_service.entity.Product;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;
import jakarta.persistence.criteria.Subquery;
import jakarta.persistence.criteria.Root;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class ProductSpecification {

    private static final String ID = "id";
    private static final String PRODUCT = "product";
    private static final String CATEGORIES = "categories";
    private static final String NAME = "name";
    private static final String PRICE_NEW = "priceNew";
    private static final String STOCK = "stockQuantity";
    private static final String STATUS = "status";
    private static final String DELETED_AT = "deletedAt";
    private static final String UPDATED_AT = "updatedAt";

    private ProductSpecification() {
    }

    public static Specification<Product> hasKeyword(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return (_, _, cb) -> cb.conjunction();
        }
        String pattern = "%" + keyword.trim().toLowerCase() + "%";
        return (root, _, cb) -> cb.or(
            cb.like(cb.lower(root.get(NAME)), pattern)
        );
    }

    public static Specification<Product> isDeleted(Boolean isDeleted) {
        if (isDeleted == null) {
            return (_, _, cb) -> cb.conjunction();
        }
        return (root, _, cb) -> isDeleted
            ? cb.isNotNull(root.get(DELETED_AT))
            : cb.isNull(root.get(DELETED_AT));
    }

    public static Specification<Product> dateBetween(Instant startDate, Instant endDate) {
        if (startDate == null && endDate == null) {
            return (_, _, cb) -> cb.conjunction();
        }
        if (endDate == null) {
            return (root, _, cb) -> cb.greaterThanOrEqualTo(root.get(UPDATED_AT), startDate);
        }
        if (startDate == null) {
            return (root, _, cb) -> cb.lessThanOrEqualTo(root.get(UPDATED_AT), endDate);
        }
        return (root, _, cb) -> cb.between(root.get(UPDATED_AT), startDate, endDate);
    }

    public static Specification<Product> hasStatus(ProductStatus status) {
        if (status == null) {
            return (_, _, cb) -> cb.conjunction();
        }
        return (root, _, cb) -> cb.equal(root.get(STATUS), status);
    }

    public static Specification<Product> hasCategory(UUID categoryId) {
        if (categoryId == null) {
            return (_, _, cb) -> cb.conjunction();
        }
        return (root, _, cb) -> cb.equal(root.join(CATEGORIES).get(ID), categoryId);
    }

    public static Specification<Product> priceBetween(BigDecimal minPrice, BigDecimal maxPrice) {
        if (minPrice == null && maxPrice == null) {
            return (_, _, cb) -> cb.conjunction();
        }
        if (maxPrice == null) {
            return (root, _, cb) -> cb.greaterThanOrEqualTo(root.get(PRICE_NEW), minPrice);
        }
        if (minPrice == null) {
            return (root, _, cb) -> cb.lessThanOrEqualTo(root.get(PRICE_NEW), maxPrice);
        }
        return (root, _, cb) -> cb.between(root.get(PRICE_NEW), minPrice, maxPrice);
    }

    public static Specification<Product> inStock(Boolean inStock) {
        if (inStock == null) {
            return (_, _, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> {
            Subquery<Integer> subquery = query.subquery(Integer.class);
            Root<ProductVariant> variant = subquery.from(ProductVariant.class);
            subquery.select(cb.literal(1))
                .where(
                    cb.equal(variant.get(PRODUCT), root),
                    cb.greaterThan(variant.get(STOCK), 0),
                    cb.isTrue(variant.get(STATUS))
                );
            return inStock ? cb.exists(subquery) : cb.not(cb.exists(subquery));
        };
    }

}
