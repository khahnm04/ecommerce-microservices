package com.ecommerce_microservices.order_service.service.impl;

import com.ecommerce_microservices.event.OrderCreatedEvent;
import com.ecommerce_microservices.order_service.dto.response.OrderDetailResponse;
import com.ecommerce_microservices.order_service.messaging.producer.OrderEventProducer;
import com.ecommerce_microservices.order_service.client.InventoryClient;
import com.ecommerce_microservices.order_service.client.ProductClient;
import com.ecommerce_microservices.order_service.client.UserClient;
import com.ecommerce_microservices.order_service.exception.ErrorCode;
import com.ecommerce_microservices.order_service.exception.OrderServiceException;
import com.ecommerce_microservices.order_service.enums.OrderStatus;
import com.ecommerce_microservices.order_service.entity.Order;
import com.ecommerce_microservices.order_service.entity.OrderItem;
import com.ecommerce_microservices.order_service.entity.ShippingAddress;
import com.ecommerce_microservices.order_service.dto.request.CreateOrderRequest;
import com.ecommerce_microservices.order_service.dto.request.CheckStockQuantityRequest;
import com.ecommerce_microservices.order_service.dto.response.CreateOrderResponse;
import com.ecommerce_microservices.order_service.dto.response.ProductVariantResponse;
import com.ecommerce_microservices.order_service.dto.response.CustomerDetailResponse;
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
import java.util.Set;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "ORDER-SERVICE")
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    private final ProductClient productClient;
    private final UserClient userClient;
    private final OrderEventProducer orderEventProducer;

    @Override
    @Transactional(readOnly = true)
    public OrderDetailResponse getOrderDetailByOrderCode(String orderCode) {
        Order order = orderRepository.findByOrderCode(orderCode)
            .orElseThrow(() -> new OrderServiceException(ErrorCode.ORDER_NOT_FOUND));
        return orderMapper.toOrderDetailResponse(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CreateOrderResponse createOrder(UUID accountId, CreateOrderRequest request) {
        checkStockQuantity(request);
        List<ProductVariantResponse> productVariants = getProductVariantsByIds(request);
        CustomerDetailResponse customer = getCustomerByAccountId(accountId);

        Map<UUID, ProductVariantResponse> productVariantMap = productVariants.stream()
            .collect(Collectors.toMap(ProductVariantResponse::productVariantId, Function.identity()));

        BigDecimal subtotal = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        for (CreateOrderRequest.OrderItem orderDetailRequest : request.orderItems()) {
            ProductVariantResponse productVariant = productVariantMap.get(orderDetailRequest.productVariantId());

            BigDecimal itemTotal = productVariant.price().multiply(BigDecimal.valueOf(orderDetailRequest.quantity()));
            subtotal = subtotal.add(itemTotal);

            OrderItem orderItem = com.ecommerce_microservices.order_service.entity.OrderItem.builder()
                .productId(productVariant.productId())
                .productVariantId(productVariant.productVariantId())
                .productVariantName(productVariant.productVariantName())
                .productVariantAvatar(productVariant.productVariantAvatar())
                .productVariantSku(productVariant.productVariantSku())
                .price(productVariant.price())
                .quantity(orderDetailRequest.quantity())
                .build();

            orderItems.add(orderItem);
        }

        String orderCode = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        BigDecimal shippingCost = BigDecimal.valueOf(30000);
        BigDecimal discountAmount = BigDecimal.valueOf(0);
        BigDecimal totalPrice = subtotal.add(shippingCost).subtract(discountAmount);
        ShippingAddress shippingAddress = orderMapper.toShippingAddress(request.shippingAddress());

        Order order = Order.builder()
            .customerId(customer.id())
            .orderCode(orderCode)
            .subtotal(subtotal)
            .shippingCost(shippingCost)
            .couponCode(request.couponCode())
            .discountAmount(discountAmount)
            .totalPrice(totalPrice)
            .deliveryNote(request.deliveryNote())
            .shippingAddress(shippingAddress)
            .status(OrderStatus.PENDING)
            .paymentMethod(request.paymentMethod())
            .build();

        orderItems.forEach(order::addOrderItem);
        Order savedOrder = orderRepository.save(order);
        log.info("Order created successfully: {}", order.getId());

        OrderCreatedEvent orderCreatedEvent = OrderCreatedEvent.builder()
            .orderId(order.getId())
            .items(orderItems.stream()
                .map(orderItem -> OrderCreatedEvent.OrderItemEvent.builder()
                    .productVariantId(orderItem.getProductVariantId())
                    .quantity(orderItem.getQuantity())
                    .build())
                .collect(Collectors.toList()))
            .build();

        orderEventProducer.sendOrderCreated(orderCreatedEvent);
        return orderMapper.toOrderCreateResponse(savedOrder);
    }

    private void checkStockQuantity(CreateOrderRequest request) {
        CheckStockQuantityRequest checkStockQuantityRequest = CheckStockQuantityRequest.builder()
            .items(request.orderItems().stream()
                .map(orderItem -> CheckStockQuantityRequest.StockQuantityItem.builder()
                    .productVariantId(orderItem.productVariantId())
                    .quantity(orderItem.quantity())
                    .build())
                .toList())
            .build();

        var checkStockQuantity = inventoryClient.checkStockQuantity(checkStockQuantityRequest);
        if (checkStockQuantity == null || checkStockQuantity.code() != 200 || checkStockQuantity.data() == null) {
            throw new OrderServiceException(ErrorCode.EXTERNAL_SERVICE_ERROR);
        }

        checkStockQuantity.data().forEach(checkStockQuantityResponse -> {
            if(Boolean.FALSE.equals(checkStockQuantityResponse.isAvailable())) {
                log.warn("Product variant out of stock: {}", checkStockQuantityResponse.productVariantId());
                throw new OrderServiceException(ErrorCode.INSUFFICIENT_STOCK);
            }
        });
    }

    private List<ProductVariantResponse> getProductVariantsByIds(CreateOrderRequest request) {
        Set<UUID> productVariantIds = request.orderItems().stream()
            .map(CreateOrderRequest.OrderItem::productVariantId)
            .collect(Collectors.toSet());

        var productVariants = productClient.getProductVariantsByIds(productVariantIds);
        if (productVariants == null || productVariants.code() != 200 || productVariants.data() == null) {
            throw new OrderServiceException(ErrorCode.EXTERNAL_SERVICE_ERROR);
        }
        return productVariants.data();
    }

    private CustomerDetailResponse getCustomerByAccountId(UUID accountId) {
        var customer = userClient.getCustomerByAccountId(accountId);
        if (customer == null || customer.code() != 200 || customer.data() == null) {
            throw new OrderServiceException(ErrorCode.EXTERNAL_SERVICE_ERROR);
        }
        return customer.data();
    }

}
