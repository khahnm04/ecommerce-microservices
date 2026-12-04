package com.ecommerce_microservices.order_service.dto.request;

import com.ecommerce_microservices.order_service.enums.PaymentMethod;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.Valid;
import java.util.List;

public record CreateOrderRequest(

    @Valid
    @NotEmpty(message = "Order items must not be empty")
    List<OrderDetailRequest> orderDetails,

    @Valid
    @NotNull(message = "Shipping address is required")
    ShippingAddressRequest shippingAddress,

    @NotNull(message = "Payment method is required")
    PaymentMethod paymentMethod,

    @Size(max = 200, message = "Delivery note must not exceed 200 characters")
    String deliveryNote

) {}
