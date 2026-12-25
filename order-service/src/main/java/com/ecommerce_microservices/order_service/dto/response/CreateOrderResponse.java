package com.ecommerce_microservices.order_service.dto.response;

import com.ecommerce_microservices.order_service.enums.OrderStatus;
import com.ecommerce_microservices.order_service.enums.PaymentMethod;
import com.ecommerce_microservices.order_service.enums.PaymentStatus;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Builder(toBuilder = true)
public record CreateOrderResponse(

    UUID id,
    String orderCode,
    BigDecimal subtotal,
    BigDecimal shippingCost,
    String couponCode,
    BigDecimal discountAmount,
    int usedPoint,
    BigDecimal pointDiscountAmount,
    BigDecimal totalPrice,
    String deliveryNote,
    ShippingAddressResponse shippingAddress,
    OrderStatus orderStatus,
    PaymentMethod paymentMethod,
    PaymentStatus paymentStatus,
    List<OrderDetailResponse> orderDetails,
    Instant createdAt,
    Instant updatedAt

) {

    @Builder
    public record OrderDetailResponse(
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
