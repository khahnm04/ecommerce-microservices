package com.ecommerce_microservices.event;

import lombok.Builder;
import java.time.Instant;

@Builder
public record ProductCreatedEvent(

    String id,
    String name,
    String description,
    Double price,
    String categoryId,
    String categoryName,
    String thumbnail,
    String status,
    Boolean inStock,
    Instant createdAt

) {}
