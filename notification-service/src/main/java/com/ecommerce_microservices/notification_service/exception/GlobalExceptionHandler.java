package com.ecommerce_microservices.notification_service.exception;

import com.ecommerce_microservices.notification_service.dto.response.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.http.ResponseEntity;
import lombok.extern.slf4j.Slf4j;
import java.util.Date;

@RestControllerAdvice
@Slf4j(topic = "GLOBAL-EXCEPTION")
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAllExceptions(
        Exception exception,
        WebRequest request
    ) {
        log.error("Exception occurred: ", exception);

        ErrorCode errorCode = ErrorCode.INTERNAL_ERROR;
        ErrorResponse response = ErrorResponse.builder()
            .timestamp(new Date().getTime())
            .code(errorCode.getCode())
            .message(errorCode.getMessage())
            .error(errorCode.getHttpStatus().getReasonPhrase())
            .path(request.getDescription(false).replace("uri=", ""))
            .build();

        return ResponseEntity.status(ErrorCode.INTERNAL_ERROR.getHttpStatus()).body(response);
    }

    @ExceptionHandler(NotificationServiceException.class)
    public ResponseEntity<ErrorResponse> handlerNotificationServiceException(
        NotificationServiceException exception,
        WebRequest request
    ) {
        ErrorResponse response = ErrorResponse.builder()
            .code(exception.getErrorCode().getCode())
            .error(exception.getErrorCode().getHttpStatus().getReasonPhrase())
            .message(exception.getMessage())
            .timestamp(new Date().getTime())
            .path(request.getDescription(false).replace("uri=", ""))
            .build();

        return ResponseEntity.status(exception.getErrorCode().getHttpStatus()).body(response);
    }

}
