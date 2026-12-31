package com.ecommerce_microservices.payment_service.dto.response;

import lombok.Builder;

@Builder
public record PaymentInitResponse(

    String gatewayTransactionId,
    String paymentUrl

) {}
