package com.ecommerce_microservices.payment_service.service.impl;

import com.ecommerce_microservices.payment_service.client.OrderClient;
import com.ecommerce_microservices.payment_service.dto.response.OrderDetailResponse;
import com.ecommerce_microservices.payment_service.enums.PaymentStatus;
import com.ecommerce_microservices.payment_service.exception.PaymentServiceException;
import com.ecommerce_microservices.payment_service.exception.ErrorCode;
import com.ecommerce_microservices.payment_service.entity.Payment;
import com.ecommerce_microservices.payment_service.dto.internal.PaymentGatewayCommand;
import com.ecommerce_microservices.payment_service.dto.request.PaymentInitRequest;
import com.ecommerce_microservices.payment_service.dto.response.PaymentInitResponse;
import com.ecommerce_microservices.payment_service.dto.response.PaymentGatewayResponse;
import com.ecommerce_microservices.payment_service.service.PaymentService;
import com.ecommerce_microservices.payment_service.repository.PaymentRepository;
import com.ecommerce_microservices.payment_service.strategy.PaymentStrategy;
import com.ecommerce_microservices.payment_service.strategy.PaymentStrategyFactory;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "PAYMENT-SERVICE")
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentStrategyFactory paymentStrategyFactory;
    private final OrderClient orderClient;

    @Transactional(rollbackFor = Exception.class)
    public PaymentInitResponse initiatePayment(PaymentInitRequest request, String clientIp) {

        var orderDetailResponse = orderClient.getOrderDetailByOrderCode(request.orderCode());
        if (orderDetailResponse == null || orderDetailResponse.code() != 200 || orderDetailResponse.data() == null) {
            throw new PaymentServiceException(ErrorCode.EXTERNAL_SERVICE_ERROR);
        }
        OrderDetailResponse order = orderDetailResponse.data();

        if ("SUCCESS".equalsIgnoreCase(order.status())) {
            throw new PaymentServiceException(ErrorCode.ORDER_ALREADY_PAID);
        }

        PaymentGatewayCommand command = PaymentGatewayCommand.builder()
            .orderCode(order.orderCode())
            .totalPrice(order.totalPrice())
            .currency(order.currency())
            .clientIp(clientIp)
            .lineItems(order.orderItems().stream()
                .map(orderItem -> PaymentGatewayCommand.LineItem.builder()
                    .name(orderItem.productVariantName())
                    .unitPrice(orderItem.price())
                    .quantity(orderItem.quantity())
                    .build())
                .toList())
            .build();

        PaymentStrategy paymentStrategy = paymentStrategyFactory.getPaymentStrategy(request.paymentGateway());
        PaymentGatewayResponse paymentGatewayResponse = paymentStrategy.processPayment(command);

        Payment payment = Payment.builder()
            .orderId(order.id())
            .paymentGateway(request.paymentGateway())
            .amount(order.totalPrice())
            .currency(order.currency())
            .gatewayTransactionId(paymentGatewayResponse.gatewayTransactionId())
            .paymentStatus(PaymentStatus.PENDING)
            .build();

        paymentRepository.save(payment);
        log.info("Payment transaction saved successfully. ID: {}, Stripe Session ID: {}",
            payment.getId(), paymentGatewayResponse.gatewayTransactionId());

        return PaymentInitResponse.builder()
            .paymentUrl(paymentGatewayResponse.paymentUrl())
            .gatewayTransactionId(paymentGatewayResponse.gatewayTransactionId())
            .build();
    }
    
}
