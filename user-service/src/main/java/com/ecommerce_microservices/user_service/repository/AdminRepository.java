package com.ecommerce_microservices.user_service.repository;

import com.ecommerce_microservices.user_service.entity.Admin;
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
public interface AdminRepository extends JpaRepository<Admin, UUID>, JpaSpecificationExecutor<Admin> {

    @EntityGraph(attributePaths = {"account", "account.roles"})
    Optional<Admin> findByIdAndDeletedAtIsNull(UUID id);

    @EntityGraph(attributePaths = {"account"})
    Optional<Admin> findByIdAndDeletedAtIsNotNull(UUID id);

    Optional<Admin> findByAccountIdAndDeletedAtIsNull(UUID id);

    @NonNull
    @Override
    @EntityGraph(attributePaths = {"account"})
    Page<Admin> findAll(@NonNull Specification<Admin> spec, @NonNull Pageable pageable);

}
