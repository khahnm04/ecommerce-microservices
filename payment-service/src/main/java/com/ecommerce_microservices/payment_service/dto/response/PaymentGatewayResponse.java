package com.ecommerce_microservices.payment_service.dto.response;

import lombok.Builder;

@Builder
public record PaymentGatewayResponse(

    String gatewayTransactionId,
    String paymentUrl

) {}
