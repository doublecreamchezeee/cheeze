package backend.model;

/**
 * Order State enumeration
 * Represents the lifecycle state of an order
 */
public enum OrderState {
    NEW,            // Order just created, not yet processed
    PARTIAL_FILLED, // Order partially executed, still has remaining quantity
    FILLED,         // Order completely executed
    CANCELLED,      // Order cancelled by user or system
    REJECTED        // Order rejected due to validation or risk management
}
