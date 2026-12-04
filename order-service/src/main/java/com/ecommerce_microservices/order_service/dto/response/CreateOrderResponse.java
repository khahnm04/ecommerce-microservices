package com.ecommerce_microservices.order_service.dto.response;

import com.ecommerce_microservices.order_service.enums.OrderStatus;
import com.ecommerce_microservices.order_service.enums.PaymentMethod;
import com.ecommerce_microservices.order_service.enums.PaymentStatus;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Builder
public record CreateOrderResponse(

    String id,
    String orderCode,
    BigDecimal subtotal,
    BigDecimal shippingCost,
    BigDecimal totalPrice,
    String deliveryNote,
    ShippingAddressResponse shippingAddress,
    OrderStatus orderStatus,
    PaymentMethod paymentMethod,
    PaymentStatus paymentStatus,
    List<OrderDetailResponse> orderDetails,
    Instant createdAt

) {}
