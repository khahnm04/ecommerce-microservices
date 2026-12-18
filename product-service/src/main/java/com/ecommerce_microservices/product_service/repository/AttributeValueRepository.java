package com.ecommerce_microservices.product_service.repository;

import com.ecommerce_microservices.product_service.entity.AttributeValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface AttributeValueRepository extends JpaRepository<AttributeValue, UUID> {

    @EntityGraph(attributePaths = "attribute")
    List<AttributeValue> findAllByIdIn(Collection<UUID> ids);

}
