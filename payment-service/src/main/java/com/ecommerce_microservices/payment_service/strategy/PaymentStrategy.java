package com.ecommerce_microservices.payment_service.strategy;

import com.ecommerce_microservices.payment_service.enums.PaymentGateway;
import com.ecommerce_microservices.payment_service.dto.response.PaymentGatewayResponse;
import com.ecommerce_microservices.payment_service.dto.internal.PaymentGatewayCommand;

public interface PaymentStrategy {

    PaymentGateway getPaymentGateway();

    PaymentGatewayResponse processPayment(PaymentGatewayCommand command);

}
