package com.ecommerce_microservices.product_service.repository;

import com.ecommerce_microservices.product_service.entity.Attribute;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttributeRepository extends JpaRepository<Attribute, UUID>, JpaSpecificationExecutor<Attribute> {

    @EntityGraph(attributePaths = "attributeValues")
    Optional<Attribute> findByIdAndDeletedAtIsNull(UUID id);

    @EntityGraph(attributePaths = "attributeValues")
    Optional<Attribute> findByIdAndDeletedAtIsNotNull(UUID id);

}
