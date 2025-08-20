package backend.exception;

/**
 * Exception thrown when matching engine operations fail
 */
public class MatchingEngineException extends BusinessException {
    
    public static final String ENGINE_NOT_AVAILABLE = "ENGINE_NOT_AVAILABLE";
    public static final String SYMBOL_NOT_SUPPORTED = "SYMBOL_NOT_SUPPORTED";
    public static final String ORDER_BOOK_ERROR = "ORDER_BOOK_ERROR";
    public static final String TRADE_EXECUTION_FAILED = "TRADE_EXECUTION_FAILED";
    public static final String ENGINE_RECOVERY_FAILED = "ENGINE_RECOVERY_FAILED";
    
    public MatchingEngineException(String errorCode, String message) {
        super(errorCode, message);
    }
    
    public MatchingEngineException(String errorCode, String message, Object... args) {
        super(errorCode, message, args);
    }
    
    public MatchingEngineException(String errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
    
    // Convenience factory methods
    public static MatchingEngineException engineNotAvailable() {
        return new MatchingEngineException(ENGINE_NOT_AVAILABLE, 
            "Matching engine is not available");
    }
    
    public static MatchingEngineException symbolNotSupported(String symbol) {
        return new MatchingEngineException(SYMBOL_NOT_SUPPORTED, 
            String.format("Symbol %s is not supported", symbol), symbol);
    }
    
    public static MatchingEngineException orderBookError(String symbol, String error) {
        return new MatchingEngineException(ORDER_BOOK_ERROR, 
            String.format("Order book error for symbol %s: %s", symbol, error), symbol, error);
    }
    
    public static MatchingEngineException tradeExecutionFailed(String orderId, String reason) {
        return new MatchingEngineException(TRADE_EXECUTION_FAILED, 
            String.format("Trade execution failed for order %s: %s", orderId, reason), orderId, reason);
    }
    
    public static MatchingEngineException recoveryFailed(String reason) {
        return new MatchingEngineException(ENGINE_RECOVERY_FAILED, 
            String.format("Engine recovery failed: %s", reason), reason);
    }
}
