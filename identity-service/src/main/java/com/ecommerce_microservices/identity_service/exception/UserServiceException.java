package com.ecommerce_microservices.identity_service.exception;

import lombok.Getter;

@Getter
public class UserServiceException extends RuntimeException {

    private final ErrorCode errorCode;

    public UserServiceException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

}
