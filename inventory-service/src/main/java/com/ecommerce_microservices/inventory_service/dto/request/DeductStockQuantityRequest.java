package com.ecommerce_microservices.inventory_service.dto.request;

import lombok.Builder;
import java.util.List;
import java.util.UUID;

@Builder
public record DeductStockQuantityRequest(

    List<OrderItem> items

) {

    @Builder
    public record OrderItem(
        UUID productVariantId,
        Integer quantity
    ) {}

}
