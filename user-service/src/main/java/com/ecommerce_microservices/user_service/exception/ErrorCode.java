package com.ecommerce_microservices.user_service.exception;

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
    CONTENT_TOO_LARGE(413, "The uploaded file is too large (maximum 8MB).", HttpStatus.CONTENT_TOO_LARGE),
    ;

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

}
