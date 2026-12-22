package com.ecommerce_microservices.event;

import lombok.Builder;
import java.util.List;
import java.util.UUID;

@Builder
public record ProductVariantCreatedEvent(

    UUID productId,
    List<ProductVariantItemEvent> items

) {

    @Builder
    public record ProductVariantItemEvent(
        UUID productVariantId,
        Integer stockQuantity
    ) {}

}
