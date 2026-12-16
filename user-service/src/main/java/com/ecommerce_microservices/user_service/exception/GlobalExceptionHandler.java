package com.ecommerce_microservices.user_service.exception;

import com.ecommerce_microservices.user_service.dto.response.ErrorResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import lombok.extern.slf4j.Slf4j;
import java.util.Date;
import java.util.List;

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

    @ExceptionHandler(UserServiceException.class)
    public ResponseEntity<ErrorResponse> handlerUserServiceException(
        UserServiceException exception,
        WebRequest request
    ) {
        ErrorResponse response = ErrorResponse.builder()
            .timestamp(new Date().getTime())
            .code(exception.getErrorCode().getCode())
            .message(exception.getMessage())
            .error(exception.getErrorCode().getHttpStatus().getReasonPhrase())
            .path(request.getDescription(false).replace("uri=", ""))
            .build();

        return ResponseEntity.status(exception.getErrorCode().getHttpStatus()).body(response);
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ErrorResponse> handleAccessDenied(
        AccessDeniedException exception,
        WebRequest request
    ) {
        ErrorCode errorCode = ErrorCode.FORBIDDEN;
        ErrorResponse body = ErrorResponse.builder()
            .timestamp(new Date().getTime())
            .code(errorCode.getCode())
            .message(exception.getMessage())
            .error(errorCode.getHttpStatus().getReasonPhrase())
            .path(request.getDescription(false).replace("uri=", ""))
            .build();

        return ResponseEntity.status(errorCode.getHttpStatus()).body(body);
    }

    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handlerMethodArgumentNotValidException(
        MethodArgumentNotValidException exception,
        WebRequest request
    ) {
        BindingResult bindingResult = exception.getBindingResult();
        List<FieldError> fieldErrors = bindingResult.getFieldErrors();
        List<String> errors = fieldErrors.stream().map(FieldError::getDefaultMessage).toList();

        ErrorResponse errorResponse = ErrorResponse.builder()
            .timestamp(new Date().getTime())
            .code(HttpStatus.BAD_REQUEST.value())
            .message(errors.size() > 1 ? String.valueOf(errors) : errors.getFirst())
            .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
            .path(request.getDescription(false).replace("uri=", ""))
            .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSizeExceeded(
        MaxUploadSizeExceededException exception,
        WebRequest request
    ) {
        ErrorCode errorCode = ErrorCode.CONTENT_TOO_LARGE;
        ErrorResponse errorResponse = ErrorResponse.builder()
            .timestamp(new Date().getTime())
            .code(errorCode.getCode())
            .message(errorCode.getMessage())
            .error(errorCode.getHttpStatus().getReasonPhrase())
            .path(request.getDescription(false).replace("uri=", ""))
            .build();

        return ResponseEntity.status(HttpStatus.CONTENT_TOO_LARGE).body(errorResponse);
    }

}
