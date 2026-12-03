package com.example.shopflow.exception;

import com.example.shopflow.api.ApiConstants;
import com.example.shopflow.api.ApiError;
import com.example.shopflow.util.CommonUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> notFound(NotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError("NOT_FOUND", CommonUtils.nullToEmpty(ex.getMessage())));
    }

    @ExceptionHandler(InvalidInputException.class)
    public ResponseEntity<ApiError> invalid(InvalidInputException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiError("INVALID_INPUT", CommonUtils.nullToEmpty(ex.getMessage())));
    }

    @ExceptionHandler(IntegrationException.class)
    public ResponseEntity<ApiError> integration(IntegrationException ex) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(new ApiError(ApiConstants.SHIPPING_ERROR, CommonUtils.nullToEmpty(ex.getMessage())));
    }
}
