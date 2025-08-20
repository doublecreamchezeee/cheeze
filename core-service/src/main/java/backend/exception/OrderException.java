package backend.exception;

/**
 * Exception thrown when an order operation fails
 */
public class OrderException extends BusinessException {
    
    public static final String ORDER_NOT_FOUND = "ORDER_NOT_FOUND";
    public static final String ORDER_ALREADY_FILLED = "ORDER_ALREADY_FILLED";
    public static final String ORDER_ALREADY_CANCELLED = "ORDER_ALREADY_CANCELLED";
    public static final String INSUFFICIENT_QUANTITY = "INSUFFICIENT_QUANTITY";
    public static final String INVALID_PRICE = "INVALID_PRICE";
    public static final String ORDER_PROCESSING_FAILED = "ORDER_PROCESSING_FAILED";
    
    public OrderException(String errorCode, String message) {
        super(errorCode, message);
    }
    
    public OrderException(String errorCode, String message, Object... args) {
        super(errorCode, message, args);
    }
    
    public OrderException(String errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
    
    // Convenience factory methods
    public static OrderException orderNotFound(String symbol, String orderId) {
        return new OrderException(ORDER_NOT_FOUND, 
            String.format("Order %s not found for symbol %s", orderId, symbol), symbol, orderId);
    }
    
    public static OrderException orderAlreadyFilled(String orderId) {
        return new OrderException(ORDER_ALREADY_FILLED, 
            String.format("Order %s is already filled", orderId), orderId);
    }
    
    public static OrderException orderAlreadyCancelled(String orderId) {
        return new OrderException(ORDER_ALREADY_CANCELLED, 
            String.format("Order %s is already cancelled", orderId), orderId);
    }
    
    public static OrderException insufficientQuantity(String orderId, String available, String requested) {
        return new OrderException(INSUFFICIENT_QUANTITY, 
            String.format("Order %s: insufficient quantity. Available: %s, Requested: %s", 
                orderId, available, requested), orderId, available, requested);
    }
    
    public static OrderException invalidPrice(String price) {
        return new OrderException(INVALID_PRICE, 
            String.format("Invalid price: %s", price), price);
    }
    
    public static OrderException processingFailed(String orderId, String reason) {
        return new OrderException(ORDER_PROCESSING_FAILED, 
            String.format("Failed to process order %s: %s", orderId, reason), orderId, reason);
    }
}
