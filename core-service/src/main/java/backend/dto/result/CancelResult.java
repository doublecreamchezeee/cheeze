package backend.dto.result;

import backend.model.Order;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

/**
 * Result class for order cancellation operations
 * Contains information about the cancelled order
 */
@Getter
@Setter
@AllArgsConstructor
public class CancelResult {
    private final boolean success;
    private final Order cancelledOrder;
    private final String reason; // Optional reason for failure
    
    // Success constructor
    public CancelResult(Order cancelledOrder) {
        this.success = true;
        this.cancelledOrder = cancelledOrder;
        this.reason = null;
    }
    
    // Failure constructor
    public CancelResult(String reason) {
        this.success = false;
        this.cancelledOrder = null;
        this.reason = reason;
    }
    
    // Static factory methods for better readability
    public static CancelResult success(Order cancelledOrder) {
        return new CancelResult(cancelledOrder);
    }
    
    public static CancelResult failure(String reason) {
        return new CancelResult(reason);
    }
}
