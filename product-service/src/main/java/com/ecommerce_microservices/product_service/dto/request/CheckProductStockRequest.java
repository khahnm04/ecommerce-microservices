package com.ecommerce_microservices.product_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.Valid;
import lombok.Builder;
import java.util.List;

@Builder
public record CheckProductStockRequest(

    @NotEmpty(message = "Product items list must not be empty")
    List<@Valid ProductStockItem> items

) {

    @Builder
    public record ProductStockItem(

        @NotBlank(message = "Product ID is required")
        String productId,

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        Integer quantity

    ) {}

}
