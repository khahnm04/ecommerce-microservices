package com.ecommerce_microservices.event;

import lombok.Builder;
import java.util.List;
import java.util.UUID;

@Builder
public record OrderCreatedEvent(

    UUID orderId,
    List<OrderItemEvent> items

) {

    @Builder
    public record OrderItemEvent(
        UUID productVariantId,
        Integer quantity
    ) {}

}
