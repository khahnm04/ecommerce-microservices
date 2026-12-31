package com.ecommerce_microservices.payment_service.dto.request;

import com.ecommerce_microservices.payment_service.enums.PaymentGateway;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PaymentInitRequest(

    @NotBlank(message = "Order code is required")
    String orderCode,

    @NotNull(message = "Payment gateway is required")
    PaymentGateway paymentGateway

) {}
