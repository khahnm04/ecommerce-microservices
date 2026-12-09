package com.ecommerce_microservices.identity_service.exception;

import lombok.Getter;

@Getter
public class IdentityServiceException extends RuntimeException {

    private final ErrorCode errorCode;

    public IdentityServiceException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

}
