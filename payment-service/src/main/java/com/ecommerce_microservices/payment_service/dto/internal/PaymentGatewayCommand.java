package com.ecommerce_microservices.payment_service.dto.internal;

import com.ecommerce_microservices.payment_service.enums.Currency;
import lombok.Builder;
import java.math.BigDecimal;
import java.util.List;

@Builder
public record PaymentGatewayCommand(

    String orderCode,
    BigDecimal totalPrice,
    Currency currency,
    String clientIp,
    List<LineItem> lineItems

) {

    @Builder
    public record LineItem (
        String name,
        Integer quantity,
        BigDecimal unitPrice
    ) {}

}
