package com.ecommerce_microservices.user_service.repository.specification;

import com.ecommerce_microservices.user_service.enums.AccountStatus;
import com.ecommerce_microservices.user_service.entity.Customer;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;
import java.time.Instant;

public final class CustomerSpecification {

    private static final String ACCOUNT = "account";
    private static final String STATUS = "status";
    private static final String FULL_NAME = "fullName";
    private static final String DELETED_AT = "deletedAt";
    private static final String UPDATED_AT = "updatedAt";

    private CustomerSpecification() {
    }

    public static Specification<Customer> hasKeyword(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return (_, _, cb) -> cb.conjunction();
        }
        String pattern = "%" + keyword.trim().toLowerCase() + "%";
        return (root, _, cb) -> cb.or(
            cb.like(cb.lower(root.get(FULL_NAME)), pattern)
        );
    }

    public static Specification<Customer> isDeleted(Boolean isDeleted) {
        if (isDeleted == null) {
            return (_, _, cb) -> cb.conjunction();
        }
        return (root, _, cb) -> isDeleted
            ? cb.isNotNull(root.get(DELETED_AT))
            : cb.isNull(root.get(DELETED_AT));
    }

    public static Specification<Customer> dateBetween(Instant startDate, Instant endDate) {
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

    public static Specification<Customer> hasStatus(AccountStatus status) {
        if (status == null) {
            return (_, _, cb) -> cb.conjunction();
        }
        return (root, _, cb) -> cb.equal(root.get(ACCOUNT).get(STATUS), status);
    }

}
