package backend.dto.result;

import backend.model.Order;
import backend.model.Trade;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Set;

/**
 * Result class for order addition operations
 * Contains information about the order processing and any trades generated
 */
@Getter
@Setter
@AllArgsConstructor
public class AddResult {
    private final boolean success;
    private final Order order;              // The processed order
    private final List<Trade> trades;       // Trades generated from matching
    private final Set<Order> matchedOrders; // Other orders that were matched against
    private final String reason;            // Optional reason for failure
    
    // Success constructor
    public AddResult(Order order, List<Trade> trades, Set<Order> matchedOrders) {
        this.success = true;
        this.order = order;
        this.trades = trades;
        this.matchedOrders = matchedOrders;
        this.reason = null;
    }
    
    // Failure constructor
    public AddResult(Order order, String reason) {
        this.success = false;
        this.order = order;
        this.trades = List.of();
        this.matchedOrders = Set.of();
        this.reason = reason;
    }
    
    // Static factory methods for better readability
    public static AddResult success(Order order, List<Trade> trades, Set<Order> matchedOrders) {
        return new AddResult(order, trades, matchedOrders);
    }
    
    public static AddResult failure(Order order, String reason) {
        return new AddResult(order, reason);
    }
    
    /**
     * Convert to MatchingResult for backward compatibility
     */
    public MatchingResult toMatchingResult() {
        Set<Order> allModifiedOrders = Set.of(order);
        if (matchedOrders != null && !matchedOrders.isEmpty()) {
            allModifiedOrders = new java.util.HashSet<>(matchedOrders);
            allModifiedOrders.add(order);
        }
        return new MatchingResult(trades != null ? trades : List.of(), allModifiedOrders);
    }
}
