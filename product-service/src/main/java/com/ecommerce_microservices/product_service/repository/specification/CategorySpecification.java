package com.ecommerce_microservices.product_service.repository.specification;

import com.ecommerce_microservices.product_service.enums.CategoryStatus;
import com.ecommerce_microservices.product_service.entity.Category;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;
import java.time.Instant;

public final class CategorySpecification {

    private static final String NAME = "name";
    private static final String STATUS = "status";
    private static final String DELETED_AT = "deletedAt";
    private static final String UPDATED_AT = "updatedAt";

    private CategorySpecification() {
    }

    public static Specification<Category> hasKeyword(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return (_, _, cb) -> cb.conjunction();
        }
        String pattern = "%" + keyword.trim().toLowerCase() + "%";
        return (root, _, cb) -> cb.or(
            cb.like(cb.lower(root.get(NAME)), pattern)
        );
    }

    public static Specification<Category> isDeleted(Boolean isDeleted) {
        if (isDeleted == null) {
            return (_, _, cb) -> cb.conjunction();
        }
        return (root, _, cb) -> isDeleted
            ? cb.isNotNull(root.get(DELETED_AT))
            : cb.isNull(root.get(DELETED_AT));
    }

    public static Specification<Category> dateBetween(Instant startDate, Instant endDate) {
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

    public static Specification<Category> hasStatus(CategoryStatus status) {
        if (status == null) {
            return (_, _, cb) -> cb.conjunction();
        }
        return (root, _, cb) -> cb.equal(root.get(STATUS), status);
    }

}
