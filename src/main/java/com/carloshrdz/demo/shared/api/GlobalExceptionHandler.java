package com.carloshrdz.demo.shared.api;

import com.carloshrdz.demo.client.application.ClientNotFoundException;
import com.carloshrdz.demo.client.application.DuplicateClientEmailException;
import com.carloshrdz.demo.order.application.InvalidOrderException;
import com.carloshrdz.demo.order.application.OrderNotFoundException;
import com.carloshrdz.demo.payment.application.InvalidPaymentException;
import com.carloshrdz.demo.product.application.ExternalProductProviderException;
import com.carloshrdz.demo.product.application.ProductNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidPaymentException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidPayment(InvalidPaymentException ex) {
        ApiErrorResponse body = buildError(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                List.of("Payment request is invalid")
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleOrderNotFound(OrderNotFoundException ex) {
        ApiErrorResponse body = buildError(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                List.of("Requested order does not exist")
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(InvalidOrderException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidOrder(InvalidOrderException ex) {
        ApiErrorResponse body = buildError(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                List.of("Order request is invalid")
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleProductNotFound(ProductNotFoundException ex) {
        ApiErrorResponse body = buildError(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                List.of("Requested product does not exist")
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(ExternalProductProviderException.class)
    public ResponseEntity<ApiErrorResponse> handleExternalProductProvider(ExternalProductProviderException ex) {
        ApiErrorResponse body = buildError(
                HttpStatus.BAD_GATEWAY,
                "External product provider is unavailable",
                List.of(ex.getMessage())
        );
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(body);
    }

    @ExceptionHandler(ClientNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleClientNotFound(ClientNotFoundException ex) {
        ApiErrorResponse body = buildError(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                List.of("Requested client does not exist")
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(DuplicateClientEmailException.class)
    public ResponseEntity<ApiErrorResponse> handleDuplicateClientEmail(DuplicateClientEmailException ex) {
        ApiErrorResponse body = buildError(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                List.of("A client with that email is already registered")
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        List<String> details = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::formatFieldError)
                .toList();

        ApiErrorResponse body = buildError(
                HttpStatus.BAD_REQUEST,
                "Validation error on request body",
                details
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraintViolations(ConstraintViolationException ex) {
        List<String> details = ex.getConstraintViolations()
                .stream()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                .toList();

        ApiErrorResponse body = buildError(
                HttpStatus.BAD_REQUEST,
                "Validation error on request parameters",
                details
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNoResourceFound(NoResourceFoundException ex) {
        ApiErrorResponse body = buildError(
                HttpStatus.NOT_FOUND,
                "Endpoint not found",
                List.of("No handler for " + ex.getHttpMethod() + " " + ex.getResourcePath())
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpectedException(Exception ex) {
        ApiErrorResponse body = buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Unexpected internal error",
                Collections.singletonList(ex.getClass().getSimpleName())
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    private ApiErrorResponse buildError(HttpStatus status, String message, List<String> details) {
        return new ApiErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                details
        );
    }

    private String formatFieldError(FieldError fieldError) {
        String validationMessage = fieldError.getDefaultMessage() == null
                ? "invalid value"
                : fieldError.getDefaultMessage();
        return fieldError.getField() + ": " + validationMessage;
    }
}
