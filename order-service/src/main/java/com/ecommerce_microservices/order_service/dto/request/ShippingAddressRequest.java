package com.ecommerce_microservices.order_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

public record ShippingAddressRequest(

    @NotBlank(message = "Recipient name is required")
    String recipientName,

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^(0|\\+84)[35789]\\d{8}$", message = "Phone number is invalid")
    String recipientPhone,

    @NotBlank(message = "Province is required")
    String province,

    @NotBlank(message = "Ward is required")
    String ward,

    @NotBlank(message = "Detail address is required")
    String detailAddress,

    BigDecimal latitude,
    BigDecimal longitude

) {}
