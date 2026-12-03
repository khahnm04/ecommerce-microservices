package com.ecommerce_microservices.order_service.exception;

import lombok.Getter;

@Getter
public class OrderServiceException extends RuntimeException {

    private final ErrorCode errorCode;

    public OrderServiceException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

}
