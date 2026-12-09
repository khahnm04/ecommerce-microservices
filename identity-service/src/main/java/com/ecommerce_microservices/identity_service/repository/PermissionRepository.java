package com.ecommerce_microservices.identity_service.repository;

import com.ecommerce_microservices.identity_service.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, UUID> {

    @Query("""
        SELECT DISTINCT p.code
        FROM Account a
        JOIN a.roles r
        JOIN r.permissions p
        WHERE a.id = :accountId
    """)
    List<String> findCodesByAccountId(UUID accountId);

    @Query("SELECT p.code FROM Permission p")
    List<String> findAllCodes();

}
