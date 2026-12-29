package com.ecommerce_microservices.order_service.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.Valid;
import lombok.Builder;
import java.util.List;
import java.util.UUID;

@Builder
public record CheckStockQuantityRequest(

    @NotEmpty(message = "Stock quantity orderItems are required")
    List<@Valid StockQuantityItem> items

) {

    @Builder
    public record StockQuantityItem(
        @NotNull(message = "Product variant ID is required")
        UUID productVariantId,

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity cannot be less than 1")
        Integer quantity
    ) {}

}
