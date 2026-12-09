package com.ecommerce_microservices.identity_service.repository;

import com.ecommerce_microservices.identity_service.entity.Role;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoleRepository extends JpaRepository<Role, UUID>, JpaSpecificationExecutor<Role> {

    @EntityGraph(attributePaths = "permissions")
    Optional<Role> findByIdAndDeletedAtIsNull(UUID id);

    @EntityGraph(attributePaths = "permissions")
    Optional<Role> findByIdAndDeletedAtIsNotNull(UUID id);

    @EntityGraph(attributePaths = "permissions")
    Optional<Role> findByCodeAndDeletedAtIsNull(String code);

}
