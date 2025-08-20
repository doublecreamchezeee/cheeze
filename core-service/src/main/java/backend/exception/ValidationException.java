package backend.exception;

/**
 * Exception thrown when validation fails
 */
public class ValidationException extends BusinessException {
    
    public static final String INVALID_INPUT = "INVALID_INPUT";
    public static final String MISSING_REQUIRED_FIELD = "MISSING_REQUIRED_FIELD";
    public static final String INVALID_FORMAT = "INVALID_FORMAT";
    public static final String VALUE_OUT_OF_RANGE = "VALUE_OUT_OF_RANGE";
    
    public ValidationException(String errorCode, String message) {
        super(errorCode, message);
    }
    
    public ValidationException(String errorCode, String message, Object... args) {
        super(errorCode, message, args);
    }
    
    public ValidationException(String errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
    
    // Convenience factory methods
    public static ValidationException invalidInput(String field, String value) {
        return new ValidationException(INVALID_INPUT, 
            String.format("Invalid input for field %s: %s", field, value), field, value);
    }
    
    public static ValidationException missingRequiredField(String field) {
        return new ValidationException(MISSING_REQUIRED_FIELD, 
            String.format("Required field %s is missing", field), field);
    }
    
    public static ValidationException invalidFormat(String field, String expectedFormat) {
        return new ValidationException(INVALID_FORMAT, 
            String.format("Invalid format for field %s. Expected: %s", field, expectedFormat), 
            field, expectedFormat);
    }
    
    public static ValidationException valueOutOfRange(String field, String min, String max, String actual) {
        return new ValidationException(VALUE_OUT_OF_RANGE, 
            String.format("Value for field %s is out of range. Min: %s, Max: %s, Actual: %s", 
                field, min, max, actual), field, min, max, actual);
    }
}
