package com.ecommerce_microservices.inventory_service.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.Valid;
import lombok.Builder;
import java.util.UUID;
import java.util.List;

@Builder
public record CreateInventoryRequest(

    @NotEmpty(message = "Inventory items are required")
    List<@Valid InventoryItem> items

) {

    @Builder
    public record InventoryItem(
        @NotNull(message = "Product variant ID is required")
        UUID productVariantId,

        @NotNull(message = "Stock quantity is required")
        @Min(value = 0, message = "Stock quantity must be greater than or equal to 0")
        Integer stockQuantity
    ) {}

}
