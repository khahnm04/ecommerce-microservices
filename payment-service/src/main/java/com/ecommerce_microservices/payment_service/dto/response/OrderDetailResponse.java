package com.ecommerce_microservices.payment_service.dto.response;

import com.ecommerce_microservices.payment_service.enums.Currency;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Builder
public record OrderDetailResponse(

    UUID id,
    String orderCode,
    BigDecimal subtotal,
    BigDecimal shippingCost,
    String couponCode,
    BigDecimal discountAmount,
    BigDecimal totalPrice,
    String deliveryNote,
    ShippingAddressResponse shippingAddress,
    Currency currency,
    String status,
    String paymentMethod,
    String paymentStatus,
    List<OrderItem> orderItems,
    Instant createdAt,
    Instant updatedAt

) {

    @Builder
    public record OrderItem(
        UUID id,
        UUID orderId,
        UUID productId,
        UUID productVariantId,
        String productVariantName,
        String productVariantAvatar,
        String productVariantSku,
        BigDecimal price,
        int quantity
    ) {}

}
