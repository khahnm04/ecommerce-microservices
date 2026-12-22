package com.ecommerce_microservices.order_service.service.impl;

import com.ecommerce_microservices.event.OrderCreatedEvent;
import com.ecommerce_microservices.order_service.client.ProductClient;
import com.ecommerce_microservices.order_service.dto.request.CheckProductStockRequest;
import com.ecommerce_microservices.order_service.dto.response.ProductStockValidationResponse;
import com.ecommerce_microservices.order_service.messaging.producer.OrderEventProducer;
import com.ecommerce_microservices.order_service.exception.ErrorCode;
import com.ecommerce_microservices.order_service.exception.OrderServiceException;
import com.ecommerce_microservices.order_service.enums.OrderStatus;
import com.ecommerce_microservices.order_service.enums.PaymentStatus;
import com.ecommerce_microservices.order_service.dto.request.CreateOrderRequest;
import com.ecommerce_microservices.order_service.dto.request.OrderDetailRequest;
import com.ecommerce_microservices.order_service.dto.response.CreateOrderResponse;
import com.ecommerce_microservices.order_service.entity.Order;
import com.ecommerce_microservices.order_service.entity.OrderDetail;
import com.ecommerce_microservices.order_service.entity.ShippingAddress;
import com.ecommerce_microservices.order_service.mapper.OrderMapper;
import com.ecommerce_microservices.order_service.service.OrderService;
import com.ecommerce_microservices.order_service.repository.OrderRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "ORDER-SERVICE")
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final OrderMapper orderMapper;
    private final OrderEventProducer orderEventProducer;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public CreateOrderResponse createOrder(String userId, CreateOrderRequest request) {
        var items = request.orderDetails().stream()
            .map(orderDetailRequest -> CheckProductStockRequest.ProductStockItem.builder()
                .productId(orderDetailRequest.productId())
                .quantity(orderDetailRequest.quantity())
                .build())
            .toList();

        var stockRequest = CheckProductStockRequest.builder()
            .items(items)
            .build();

        var validateProductStock = productClient.validateProductStock(stockRequest);
        if (validateProductStock == null || validateProductStock.code() != 200 || validateProductStock.data() == null) {
            throw new OrderServiceException(ErrorCode.EXTERNAL_SERVICE_ERROR);
        }

        List<ProductStockValidationResponse> productResponses = validateProductStock.data();
        productResponses.forEach(productResponse -> {
            if (Boolean.FALSE.equals(productResponse.isAvailable())) {
                log.warn("Product out of stock: {}", productResponse.productId());
                throw new OrderServiceException(ErrorCode.PRODUCT_OUT_OF_STOCK);
            }
        });

        Map<String, ProductStockValidationResponse> productMap = productResponses.stream()
            .collect(Collectors.toMap(ProductStockValidationResponse::productId, Function.identity()));

        BigDecimal subtotal = BigDecimal.ZERO;
        List<OrderDetail> orderDetails = new ArrayList<>();
        for (OrderDetailRequest itemRequest : request.orderDetails()) {
            ProductStockValidationResponse product = productMap.get(itemRequest.productId());
            BigDecimal itemTotal = product.price().multiply(BigDecimal.valueOf(itemRequest.quantity()));
            subtotal = subtotal.add(itemTotal);
            OrderDetail detail = OrderDetail.builder()
                .productId(product.productId())
                .productName(product.productName())
                .productThumbnail(product.productThumbnail())
                .price(product.price())
                .quantity(itemRequest.quantity())
                .build();
            orderDetails.add(detail);
        }

        BigDecimal shippingCost = BigDecimal.valueOf(30000);
        BigDecimal totalPrice = subtotal.add(shippingCost);

        String orderCode = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        ShippingAddress shippingAddress = orderMapper.toShippingAddress(request.shippingAddress());

        Order order = Order.builder()
            .userId(userId)
            .orderCode(orderCode)
            .subtotal(subtotal)
            .shippingCost(shippingCost)
            .totalPrice(totalPrice)
            .deliveryNote(request.deliveryNote())
            .shippingAddress(shippingAddress)
            .orderStatus(OrderStatus.PENDING)
            .paymentMethod(request.paymentMethod())
            .paymentStatus(PaymentStatus.PENDING)
            .build();

        orderDetails.forEach(order::addOrderDetail);
        orderRepository.save(order);
        log.info("Order created successfully: {}", order.getId());

        OrderCreatedEvent createdEvent = OrderCreatedEvent.builder()
            .orderId(order.getId())
            .items(orderDetails.stream()
                .map(detail -> OrderCreatedEvent.OrderItemEvent.builder()
                    .productId(detail.getProductId())
                    .quantity(detail.getQuantity())
                    .build())
                .collect(Collectors.toList()))
            .build();
        orderEventProducer.send(createdEvent);

        return orderMapper.toCreateOrderResponse(order);
    }

}
