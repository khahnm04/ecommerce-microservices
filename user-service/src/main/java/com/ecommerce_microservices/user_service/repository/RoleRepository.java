package com.ecommerce_microservices.user_service.repository;

import com.ecommerce_microservices.user_service.entity.Role;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;
import java.util.UUID;

@Repository
public interface RoleRepository extends JpaRepository<Role, UUID>, JpaSpecificationExecutor<Role> {

    @EntityGraph(attributePaths = {"permissions"})
    Optional<Role> findByIdAndDeletedAtIsNull(UUID id);

    Optional<Role> findByIdAndDeletedAtIsNotNull(UUID id);

    @EntityGraph(attributePaths = {"permissions"})
    Optional<Role> findByCodeAndDeletedAtIsNull(String code);

    @Query("""
        SELECT r FROM Role r
        LEFT JOIN FETCH r.permissions
        WHERE r.code IN :roleCodes
    """)
    List<Role> findPermissionByRoleCodes(List<String> roleCodes);

}
