package com.idm.customerpolicy.exception;

import com.idm.customerpolicy.exception.dto.ErrorDetailDto;
import com.idm.customerpolicy.exception.dto.ErrorResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<ErrorResponseDto>> handleValidation(WebExchangeBindException ex) {

        List<ErrorDetailDto> details = ex.getFieldErrors().stream()
                .map(error -> new ErrorDetailDto(
                        error.getField(),
                        mapValidationMessage(error)
                ))
                .toList();

        ErrorResponseDto response = new ErrorResponseDto(
                "BAD_REQUEST",
                "Validation failed",
                details
        );

        return Mono.just(ResponseEntity.badRequest().body(response));
    }

    @ExceptionHandler(NotFoundException.class)
    public Mono<ResponseEntity<ErrorResponseDto>> handleNotFound(NotFoundException ex) {
        ErrorResponseDto response = new ErrorResponseDto(
                "NOT_FOUND",
                ex.getMessage(),
                List.of()
        );

        return Mono.just(ResponseEntity.status(404).body(response));
    }

    @ExceptionHandler(BusinessException.class)
    public Mono<ResponseEntity<ErrorResponseDto>> handleBusiness(BusinessException ex) {
        ErrorResponseDto response = new ErrorResponseDto(
                "BUSINESS_ERROR",
                ex.getMessage(),
                List.of()
        );

        return Mono.just(ResponseEntity.badRequest().body(response));
    }

    private String mapValidationMessage(FieldError error) {
        return switch (error.getField()) {
            case "name" -> "name is required";
            case "document" -> "document is required";
            case "email" -> "email must be a valid email";
            case "customerId" -> "customerId must be greater than 0";
            default -> error.getDefaultMessage();
        };
    }
}