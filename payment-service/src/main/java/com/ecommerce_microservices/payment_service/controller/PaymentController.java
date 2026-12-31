package com.ecommerce_microservices.payment_service.controller;

import com.ecommerce_microservices.payment_service.dto.request.PaymentInitRequest;
import com.ecommerce_microservices.payment_service.dto.response.ApiResponse;
import com.ecommerce_microservices.payment_service.dto.response.PaymentInitResponse;
import com.ecommerce_microservices.payment_service.service.PaymentService;
import com.ecommerce_microservices.payment_service.util.HttpUtils;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.HttpStatus;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Validated
@RestController
@RequestMapping("${api.prefix}/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/initiate")
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<PaymentInitResponse> initiatePayment(
        @Valid @RequestBody PaymentInitRequest request,
        HttpServletRequest httpServletRequest
    ) {
        String clientIp = HttpUtils.getClientIpAddress(httpServletRequest);
        var data = paymentService.initiatePayment(request, clientIp);
        return ApiResponse.<PaymentInitResponse>builder()
            .code(HttpStatus.CREATED.value())
            .message("Payment initiated successfully")
            .data(data)
            .build();
    }

}
