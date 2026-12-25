package com.ecommerce_microservices.order_service.dto.request;

import com.ecommerce_microservices.order_service.enums.PaymentMethod;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

public record CreateOrderRequest(

    @NotEmpty(message = "Order details are required")
    List<@Valid OrderDetailRequest> items,

    @Valid
    @NotNull(message = "shipping address is required")
    ShippingAddressRequest shippingAddress,

    String couponCode,
    Integer usedPoint,
    String deliveryNote,

    @NotNull(message = "Payment method is required")
    PaymentMethod paymentMethod

) {

    public record OrderDetailRequest(
        @NotNull(message = "Product variant ID is required")
        UUID productVariantId,

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity cannot be less than 1")
        Integer quantity
    ) {}

}
