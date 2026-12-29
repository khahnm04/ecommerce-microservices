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

    TOKEN_GENERATION_FAILED(500, "Failed to generate JWT token", HttpStatus.INTERNAL_SERVER_ERROR),
    TOKEN_EXPIRED(401, "JWT token has expired", HttpStatus.UNAUTHORIZED),
    TOKEN_INVALID(401, "Invalid JWT token", HttpStatus.UNAUTHORIZED),

    MISSING_LOGOUT_INFO(400, "Authorization header or refresh token is missing", HttpStatus.BAD_REQUEST),

    MEDIA_UPLOAD_FAILED(500, "Failed to upload file to media service", HttpStatus.INTERNAL_SERVER_ERROR),
    CONTENT_TOO_LARGE(413, "The uploaded file is too large (maximum 8MB).", HttpStatus.CONTENT_TOO_LARGE),

    ACCOUNT_ALREADY_EXISTS(409, "Account already exists", HttpStatus.CONFLICT),
    ACCOUNT_NOT_FOUND(404, "Account not found", HttpStatus.NOT_FOUND),

    ROLE_ALREADY_EXISTS(409, "Role already exists", HttpStatus.CONFLICT),
    ROLE_NOT_FOUND(404, "Role not found", HttpStatus.NOT_FOUND),

    ADMIN_ALREADY_EXISTS(409, "Admin already exists", HttpStatus.CONFLICT),
    ADMIN_NOT_FOUND(404, "Admin not found", HttpStatus.NOT_FOUND),

    CUSTOMER_ALREADY_EXISTS(409, "Customer already exists", HttpStatus.CONFLICT),
    CUSTOMER_NOT_FOUND(404, "Customer not found", HttpStatus.NOT_FOUND),
    ;

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

}
