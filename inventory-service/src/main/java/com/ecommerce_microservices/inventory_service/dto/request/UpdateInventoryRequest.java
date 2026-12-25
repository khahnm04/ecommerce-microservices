package com.ecommerce_microservices.inventory_service.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.Builder;
import java.util.List;
import java.util.UUID;

@Builder
public record UpdateInventoryRequest(

    @NotEmpty(message = "Create Inventory Items are required")
    List<UpdateInventoryItem> items

) {

    @Builder
    public record UpdateInventoryItem(
        @NotNull(message = "Product variant ID is required")
        UUID productVariantId,

        @NotNull(message = "Stock quantity is required")
        @Min(value = 0, message = "Stock quantity must be greater than or equal to 0")
        Integer stockQuantity
    ) {}

}
