package backend.exception;

/**
 * Example service demonstrating proper exception usage
 * This shows how to integrate the exception handling system with business logic
 */
public class ExceptionUsageExample {
    
    /**
     * Example method showing how to use OrderException
     */
    public void processOrderExample(String symbol, String orderId) {
        // Check if order exists
        if (!orderExists(orderId)) {
            throw OrderException.orderNotFound(symbol, orderId);
        }
        
        // Check if order is already filled
        if (isOrderFilled(orderId)) {
            throw OrderException.orderAlreadyFilled(orderId);
        }
        
        // Validate price
        if (!isValidPrice("invalid-price")) {
            throw OrderException.invalidPrice("invalid-price");
        }
        
        // Process order...
    }
    
    /**
     * Example method showing how to use MatchingEngineException
     */
    public void engineOperationExample(String symbol) {
        // Check if symbol is supported
        if (!isSupportedSymbol(symbol)) {
            throw MatchingEngineException.symbolNotSupported(symbol);
        }
        
        // Check if engine is available
        if (!isEngineAvailable()) {
            throw MatchingEngineException.engineNotAvailable();
        }
        
        // Process operation...
    }
    
    /**
     * Example method showing how to use ValidationException
     */
    public void validateInputExample(String field, String value) {
        if (value == null || value.trim().isEmpty()) {
            throw ValidationException.missingRequiredField(field);
        }
        
        if (!isValidFormat(value)) {
            throw ValidationException.invalidFormat(field, "Expected format: XXX-YYY");
        }
        
        if (!isInRange(value)) {
            throw ValidationException.valueOutOfRange(field, "1", "100", value);
        }
    }
    
    // Dummy helper methods for demonstration
    private boolean orderExists(String orderId) { return false; }
    private boolean isOrderFilled(String orderId) { return false; }
    private boolean isValidPrice(String price) { return false; }
    private boolean isSupportedSymbol(String symbol) { return false; }
    private boolean isEngineAvailable() { return true; }
    private boolean isValidFormat(String value) { return true; }
    private boolean isInRange(String value) { return true; }
}
