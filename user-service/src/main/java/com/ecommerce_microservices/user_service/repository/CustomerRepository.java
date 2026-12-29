package com.ecommerce_microservices.user_service.repository;

import com.ecommerce_microservices.user_service.entity.Customer;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;
import org.jspecify.annotations.NonNull;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, UUID>, JpaSpecificationExecutor<Customer> {

    @EntityGraph(attributePaths = {"account", "account.roles"})
    Optional<Customer> findByIdAndDeletedAtIsNull(UUID id);

    @EntityGraph(attributePaths = {"account"})
    Optional<Customer> findByIdAndDeletedAtIsNotNull(UUID id);

    Optional<Customer> findByAccountIdAndDeletedAtIsNull(UUID accountId);

    @NonNull
    @Override
    @EntityGraph(attributePaths = {"account"})
    Page<Customer> findAll(@NonNull Specification<Customer> spec, @NonNull Pageable pageable);

}
