package backend.dto.result;

import backend.model.Order;
import backend.model.Trade;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Set;

/**
 * Result class for order modification operations
 * Contains information about the modification process including any trades generated
 */
@Getter
@Setter
@AllArgsConstructor
public class ModifyResult {
    private final boolean success;
    private final Order originalOrder;    // The cancelled original order
    private final Order newOrder;         // The new order created (may be null if failed)
    private final List<Trade> trades;     // Trades generated from the new order
    private final String reason;          // Optional reason for failure
    
    // Success constructor
    public ModifyResult(Order originalOrder, Order newOrder, List<Trade> trades) {
        this.success = true;
        this.originalOrder = originalOrder;
        this.newOrder = newOrder;
        this.trades = trades;
        this.reason = null;
    }
    
    // Failure constructor
    public ModifyResult(Order originalOrder, String reason) {
        this.success = false;
        this.originalOrder = originalOrder;
        this.newOrder = null;
        this.trades = List.of();
        this.reason = reason;
    }
    
    // Complete failure constructor (order not found)
    public ModifyResult(String reason) {
        this.success = false;
        this.originalOrder = null;
        this.newOrder = null;
        this.trades = List.of();
        this.reason = reason;
    }
    
    // Static factory methods for better readability
    public static ModifyResult success(Order originalOrder, Order newOrder, List<Trade> trades) {
        return new ModifyResult(originalOrder, newOrder, trades);
    }
    
    public static ModifyResult failure(Order originalOrder, String reason) {
        return new ModifyResult(originalOrder, reason);
    }
    
    public static ModifyResult failure(String reason) {
        return new ModifyResult(reason);
    }
}
