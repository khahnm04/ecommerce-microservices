package com.ecommerce_microservices.user_service.repository;

import com.ecommerce_microservices.user_service.entity.Customer;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, UUID>, JpaSpecificationExecutor<Customer> {

    @EntityGraph(attributePaths = {"account", "account.roles"})
    Optional<Customer> findByIdAndDeletedAtIsNull(UUID id);

    @EntityGraph(attributePaths = {"account", "account.roles"})
    Optional<Customer> findByIdAndDeletedAtIsNotNull(UUID id);

    Optional<Customer> findByAccount_Id(UUID accountId);

    @EntityGraph(attributePaths = "account")
    Page<Customer> findAll(Specification<Customer> spec, Pageable pageable);

}
