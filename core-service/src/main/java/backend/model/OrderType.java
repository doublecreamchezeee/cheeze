package backend.model;

/**
 * Order Type enumeration
 * Represents different types of orders supported by the matching engine
 */
public enum OrderType {
    MARKET,     // Execute immediately at best available price
    LIMIT;      // Execute only at specified price or better
    
    // Future enhancements:
    // STOP,       // Triggered when market reaches specified price
    // IOC         // Immediate or Cancel - execute immediately, cancel remainder
}
