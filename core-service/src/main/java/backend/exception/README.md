# Exception Handling System

This document describes the comprehensive exception handling system implemented in the application.

## Overview

The exception handling system follows best practices for enterprise applications:

- **Structured Error Responses**: Consistent JSON error format across all endpoints
- **Proper HTTP Status Codes**: Semantically correct status codes for different error types
- **Comprehensive Logging**: Detailed logging with correlation IDs for debugging
- **Security-Conscious**: No sensitive information exposed in error responses
- **Trace IDs**: Unique identifiers for error correlation and debugging

## Exception Hierarchy

```
Exception
└── RuntimeException
    └── BusinessException (abstract)
        ├── OrderException
        ├── MatchingEngineException
        └── ValidationException
```

## Exception Classes

### BusinessException (Abstract Base)
- Base class for all business-related exceptions
- Contains error code and message
- Supports parameterized messages

### OrderException
Handles order-related business errors:
- `ORDER_NOT_FOUND`: Order doesn't exist
- `ORDER_ALREADY_FILLED`: Order is already completely filled
- `ORDER_ALREADY_CANCELLED`: Order is already cancelled
- `INSUFFICIENT_QUANTITY`: Not enough quantity available
- `INVALID_PRICE`: Price validation failed
- `ORDER_PROCESSING_FAILED`: General processing failure

### MatchingEngineException
Handles matching engine errors:
- `ENGINE_NOT_AVAILABLE`: Matching engine is down
- `SYMBOL_NOT_SUPPORTED`: Trading symbol not supported
- `ORDER_BOOK_ERROR`: Order book operation failed
- `TRADE_EXECUTION_FAILED`: Trade execution failed
- `ENGINE_RECOVERY_FAILED`: Engine recovery failed

### ValidationException
Handles validation errors:
- `INVALID_INPUT`: Invalid input value
- `MISSING_REQUIRED_FIELD`: Required field missing
- `INVALID_FORMAT`: Wrong format
- `VALUE_OUT_OF_RANGE`: Value outside allowed range

## Error Response Format

All errors return a standardized JSON response:

```json
{
  "status": "error",
  "errorCode": "ORDER_NOT_FOUND",
  "message": "Order 123e4567-e89b-12d3-a456-426614174000 not found for symbol BTC/USDT",
  "path": "/api/v1/orders/BTC-USDT/123e4567-e89b-12d3-a456-426614174000",
  "timestamp": "2025-08-20T10:30:00Z",
  "traceId": "abc12345",
  "validationErrors": {
    "price": "Price must be positive",
    "quantity": "Quantity is required"
  }
}
```

## HTTP Status Code Mapping

| Exception Type | HTTP Status | Description |
|---------------|-------------|-------------|
| ORDER_NOT_FOUND | 404 | Resource not found |
| ORDER_ALREADY_FILLED | 409 | Conflict with current state |
| ORDER_ALREADY_CANCELLED | 409 | Conflict with current state |
| INSUFFICIENT_QUANTITY | 409 | Conflict with available resources |
| INVALID_PRICE | 409 | Business rule violation |
| SYMBOL_NOT_SUPPORTED | 400 | Invalid request parameter |
| ENGINE_NOT_AVAILABLE | 503 | Service temporarily unavailable |
| Validation errors | 400 | Bad request |
| Unexpected errors | 500 | Internal server error |

## Usage Examples

### Throwing Business Exceptions

```java
// Order not found
throw OrderException.orderNotFound("BTC/USDT", orderId.toString());

// Order already filled
throw OrderException.orderAlreadyFilled(orderId.toString());

// Engine not available
throw MatchingEngineException.engineNotAvailable();

// Symbol not supported
throw MatchingEngineException.symbolNotSupported("INVALID/SYMBOL");

// Validation error
throw ValidationException.invalidInput("price", "negative-value");
```

### Exception Handling Flow

1. **Business Logic**: Service throws appropriate business exception
2. **Global Handler**: `GlobalExceptionHandler` catches exception
3. **Status Mapping**: Maps exception type to appropriate HTTP status
4. **Response Building**: Creates standardized error response
5. **Logging**: Logs error with trace ID for debugging
6. **Client Response**: Returns JSON error response

## Validation Integration

The system integrates with Bean Validation (JSR-303):

- `@Valid` annotations trigger automatic validation
- Validation errors are caught and formatted consistently
- Field-level and class-level validations supported
- Custom validation messages included in response

## Best Practices

### For Developers

1. **Use Specific Exceptions**: Choose the most specific exception type
2. **Provide Context**: Include relevant IDs and values in error messages
3. **Use Factory Methods**: Use convenience factory methods for common scenarios
4. **Don't Expose Internals**: Keep technical details out of user-facing messages
5. **Log Appropriately**: Use appropriate log levels (WARN for business errors, ERROR for system errors)

### For Error Messages

1. **Be Descriptive**: Clearly explain what went wrong
2. **Be Actionable**: Suggest how to fix the issue when possible
3. **Be Consistent**: Use consistent terminology and format
4. **Be Secure**: Don't expose sensitive information

## Monitoring and Debugging

### Trace IDs
- Each error gets a unique 8-character trace ID
- Use trace ID to correlate logs and debug issues
- Include trace ID in support requests

### Logging
- Business errors logged at WARN level
- System errors logged at ERROR level
- Full stack traces for unexpected errors
- Structured logging with trace ID

### Metrics
Consider adding metrics for:
- Error counts by type
- Error rates by endpoint
- Response times for error scenarios
- Most common error patterns

## Testing

### Unit Tests
Test exception scenarios:
```java
@Test
void shouldThrowOrderNotFoundException() {
    assertThatThrownBy(() -> orderService.getOrder("invalid-id"))
        .isInstanceOf(OrderException.class)
        .hasMessageContaining("not found");
}
```

### Integration Tests
Test error responses:
```java
@Test
void shouldReturn404ForNonExistentOrder() {
    mockMvc.perform(get("/api/v1/orders/BTC-USDT/invalid-id"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.errorCode").value("ORDER_NOT_FOUND"));
}
```
