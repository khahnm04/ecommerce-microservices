package com.ecommerce_microservices.order_service.dto.response;

import com.ecommerce_microservices.order_service.enums.OrderStatus;
import com.ecommerce_microservices.order_service.enums.PaymentMethod;
import com.ecommerce_microservices.order_service.enums.PaymentStatus;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Builder
public record CreateOrderResponse(

    UUID id,
    String orderCode,
    BigDecimal subtotal,
    BigDecimal shippingCost,
    String couponCode,
    BigDecimal discountAmount,
    BigDecimal totalPrice,
    String deliveryNote,
    ShippingAddressResponse shippingAddress,
    OrderStatus status,
    PaymentMethod paymentMethod,
    PaymentStatus paymentStatus,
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
