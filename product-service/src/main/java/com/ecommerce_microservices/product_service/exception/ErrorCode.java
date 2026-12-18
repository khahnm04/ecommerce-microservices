package com.ecommerce_microservices.product_service.exception;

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

    CATEGORY_ALREADY_EXISTS(409, "Category already existed", HttpStatus.CONFLICT),
    CATEGORY_NOT_FOUND(404, "Category not found", HttpStatus.NOT_FOUND),
    CATEGORY_PARENT_INVALID(400, "The parent category is invalid", HttpStatus.BAD_REQUEST),
    CATEGORY_HAS_CHILDREN(400, "Category has child categories", HttpStatus.BAD_REQUEST),

    ATTRIBUTE_ALREADY_EXISTS(409, "Attribute already existed", HttpStatus.CONFLICT),
    ATTRIBUTE_NOT_FOUND(404, "Attribute not found", HttpStatus.NOT_FOUND),
    ATTRIBUTE_VALUE_NOT_FOUND(404, "Attribute value not found", HttpStatus.NOT_FOUND),

    PRODUCT_ALREADY_EXISTS(409, "Product already existed", HttpStatus.CONFLICT),
    PRODUCT_NOT_FOUND(404, "Product not found", HttpStatus.NOT_FOUND),
    PRODUCT_ACCESS_DENIED(403, "You do not have permission to access this product", HttpStatus.FORBIDDEN),
    INSUFFICIENT_STOCK(400, "Product is out of stock or insufficient quantity", HttpStatus.BAD_REQUEST),
    ;

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

}
