package com.ecommerce_microservices.payment_service.dto.response;

import lombok.Builder;
import java.math.BigDecimal;

@Builder
public record ShippingAddressResponse(

    String recipientName,
    String recipientPhone,
    String province,
    String ward,
    String detailAddress,
    BigDecimal longitude,
    BigDecimal latitude

) {}
