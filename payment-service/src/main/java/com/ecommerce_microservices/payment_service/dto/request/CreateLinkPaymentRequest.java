package com.ecommerce_microservices.payment_service.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateLinkPaymentRequest(

    @NotBlank(message = "Order code is required")
    String orderCode

) {}
