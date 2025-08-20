package backend.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Global exception handler for REST controllers
 * 
 * Provides comprehensive error handling following best practices:
 * - Structured error responses
 * - Proper HTTP status codes
 * - Detailed logging
 * - Security-conscious error messages
 * - Correlation IDs for tracing
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String ERROR_STATUS = "error";
    private static final String VALIDATION_ERROR_CODE = "VALIDATION_ERROR";
    private static final String INTERNAL_ERROR_CODE = "INTERNAL_ERROR";
    private static final String NOT_FOUND_ERROR_CODE = "NOT_FOUND";
    private static final String BAD_REQUEST_ERROR_CODE = "BAD_REQUEST";
    private static final String METHOD_NOT_ALLOWED_ERROR_CODE = "METHOD_NOT_ALLOWED";
    
    /**
     * Handle business exceptions
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            BusinessException ex, HttpServletRequest request) {
        
        String traceId = generateTraceId();
        
        log.warn("Business exception occurred [traceId={}]: {}", traceId, ex.getMessage(), ex);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .status(ERROR_STATUS)
            .errorCode(ex.getErrorCode())
            .message(ex.getMessage())
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();
        
        HttpStatus status = determineHttpStatusForBusinessException(ex);
        return new ResponseEntity<>(errorResponse, status);
    }
    
    /**
     * Handle validation errors from @Valid annotations
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        
        String traceId = generateTraceId();
        
        Map<String, String> validationErrors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            if (error instanceof FieldError) {
                String fieldName = ((FieldError) error).getField();
                String errorMessage = error.getDefaultMessage();
                validationErrors.put(fieldName, errorMessage);
            } else {
                // Class-level validations
                String errorMessage = error.getDefaultMessage();
                validationErrors.put("validation", errorMessage);
            }
        });
        
        log.warn("Validation error occurred [traceId={}]: {}", traceId, validationErrors);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .status(ERROR_STATUS)
            .errorCode(VALIDATION_ERROR_CODE)
            .message("Validation failed")
            .path(request.getRequestURI())
            .validationErrors(validationErrors)
            .traceId(traceId)
            .build();
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handle constraint violation exceptions (for path variables, request parameters)
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolationException(
            ConstraintViolationException ex, HttpServletRequest request) {
        
        String traceId = generateTraceId();
        
        Map<String, String> validationErrors = new HashMap<>();
        ex.getConstraintViolations().forEach(violation -> {
            String fieldName = violation.getPropertyPath().toString();
            String errorMessage = violation.getMessage();
            validationErrors.put(fieldName, errorMessage);
        });
        
        log.warn("Constraint violation occurred [traceId={}]: {}", traceId, validationErrors);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .status(ERROR_STATUS)
            .errorCode(VALIDATION_ERROR_CODE)
            .message("Constraint validation failed")
            .path(request.getRequestURI())
            .validationErrors(validationErrors)
            .traceId(traceId)
            .build();
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handle malformed JSON requests
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
        
        String traceId = generateTraceId();
        
        log.warn("Malformed request body [traceId={}]: {}", traceId, ex.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .status(ERROR_STATUS)
            .errorCode(BAD_REQUEST_ERROR_CODE)
            .message("Malformed request body")
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handle method argument type mismatch (e.g., invalid UUID format)
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        
        String traceId = generateTraceId();
        
        log.warn("Method argument type mismatch [traceId={}]: {}", traceId, ex.getMessage());
        
        String message = String.format("Invalid value for parameter '%s': %s", 
            ex.getName(), ex.getValue());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .status(ERROR_STATUS)
            .errorCode(BAD_REQUEST_ERROR_CODE)
            .message(message)
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handle missing request parameters
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingServletRequestParameterException(
            MissingServletRequestParameterException ex, HttpServletRequest request) {
        
        String traceId = generateTraceId();
        
        log.warn("Missing request parameter [traceId={}]: {}", traceId, ex.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .status(ERROR_STATUS)
            .errorCode(BAD_REQUEST_ERROR_CODE)
            .message(String.format("Missing required parameter: %s", ex.getParameterName()))
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handle missing path variables
     */
    @ExceptionHandler(MissingPathVariableException.class)
    public ResponseEntity<ErrorResponse> handleMissingPathVariableException(
            MissingPathVariableException ex, HttpServletRequest request) {
        
        String traceId = generateTraceId();
        
        log.warn("Missing path variable [traceId={}]: {}", traceId, ex.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .status(ERROR_STATUS)
            .errorCode(BAD_REQUEST_ERROR_CODE)
            .message(String.format("Missing required path variable: %s", ex.getVariableName()))
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handle HTTP method not supported
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleHttpRequestMethodNotSupportedException(
            HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        
        String traceId = generateTraceId();
        
        log.warn("HTTP method not supported [traceId={}]: {}", traceId, ex.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .status(ERROR_STATUS)
            .errorCode(METHOD_NOT_ALLOWED_ERROR_CODE)
            .message(String.format("HTTP method %s not supported for this endpoint", ex.getMethod()))
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();
        
        return new ResponseEntity<>(errorResponse, HttpStatus.METHOD_NOT_ALLOWED);
    }
    
    /**
     * Handle 404 Not Found
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoHandlerFoundException(
            NoHandlerFoundException ex, HttpServletRequest request) {
        
        String traceId = generateTraceId();
        
        log.warn("No handler found [traceId={}]: {}", traceId, ex.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .status(ERROR_STATUS)
            .errorCode(NOT_FOUND_ERROR_CODE)
            .message("The requested resource was not found")
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();
        
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }
    
    /**
     * Handle all other unexpected exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {
        
        String traceId = generateTraceId();
        
        log.error("Unexpected error occurred [traceId={}]: {}", traceId, ex.getMessage(), ex);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .status(ERROR_STATUS)
            .errorCode(INTERNAL_ERROR_CODE)
            .message("An unexpected error occurred")
            .path(request.getRequestURI())
            .traceId(traceId)
            .build();
        
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    
    /**
     * Determine appropriate HTTP status for business exceptions
     */
    private HttpStatus determineHttpStatusForBusinessException(BusinessException ex) {
        return switch (ex.getErrorCode()) {
            case OrderException.ORDER_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case OrderException.ORDER_ALREADY_FILLED, 
                 OrderException.ORDER_ALREADY_CANCELLED,
                 OrderException.INSUFFICIENT_QUANTITY,
                 OrderException.INVALID_PRICE -> HttpStatus.CONFLICT;
            case MatchingEngineException.SYMBOL_NOT_SUPPORTED -> HttpStatus.BAD_REQUEST;
            case MatchingEngineException.ENGINE_NOT_AVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
            case ValidationException.INVALID_INPUT,
                 ValidationException.MISSING_REQUIRED_FIELD,
                 ValidationException.INVALID_FORMAT,
                 ValidationException.VALUE_OUT_OF_RANGE -> HttpStatus.BAD_REQUEST;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }
    
    /**
     * Generate unique trace ID for error correlation
     */
    private String generateTraceId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
