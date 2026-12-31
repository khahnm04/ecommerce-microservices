package com.ecommerce_microservices.payment_service.exception;

import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import lombok.Getter;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    INTERNAL_ERROR(500, "Unexpected error occurred while processing request in backend service", HttpStatus.INTERNAL_SERVER_ERROR),
    EXTERNAL_SERVICE_ERROR(502, "Failed to communicate with external service", HttpStatus.BAD_GATEWAY),
    UNAUTHORIZED(401, "Unauthorized", HttpStatus.UNAUTHORIZED),
    FORBIDDEN(403, "Forbidden", HttpStatus.FORBIDDEN),

    ORDER_ALREADY_PAID(400, "This order has already been paid", HttpStatus.BAD_REQUEST),
    PAYMENT_AMOUNT_MISMATCH(400, "Payment amount mismatch", HttpStatus.BAD_REQUEST),
    STRIPE_INTEGRATION_FAILED(500, "Stripe integration failed", HttpStatus.INTERNAL_SERVER_ERROR),
    PAYPAL_INTEGRATION_FAILED(500, "PayPal integration failed", HttpStatus.INTERNAL_SERVER_ERROR),
    ;

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

}
