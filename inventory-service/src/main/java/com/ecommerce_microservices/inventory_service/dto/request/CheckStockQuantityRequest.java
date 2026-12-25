package com.ecommerce_microservices.inventory_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

public record CheckStockQuantityRequest (

    @NotEmpty(message = "Stock quantity items are required")
    List<@Valid StockQuantityItem> items

) {

    public record StockQuantityItem(
        @NotBlank(message = "Product variant ID cannot be blank")
        UUID productVariantId,

        @NotNull(message = "Quantity cannot be null")
        @Min(value = 1, message = "Quantity cannot be less than 1")
        Integer quantity
    ) {}

}
