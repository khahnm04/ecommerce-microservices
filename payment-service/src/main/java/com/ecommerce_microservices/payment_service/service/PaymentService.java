package com.ecommerce_microservices.payment_service.service;

import com.ecommerce_microservices.payment_service.dto.request.PaymentInitRequest;
import com.ecommerce_microservices.payment_service.dto.response.PaymentInitResponse;

public interface PaymentService {

    PaymentInitResponse initiatePayment(PaymentInitRequest request, String clientIp);

}
