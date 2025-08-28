package backend.service;

import backend.dto.result.MatchingResult;
import backend.model.Order;
import backend.model.OrderState;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MatchingEngine - Core service for order processing and trade execution
 * 
 * Main responsibilities as defined in README:
 * - Order Processing: Accept, validate, and process incoming orders
 * - Price-Time Priority Matching: Match orders based on best price first, then time priority
 * - Liquidity Management: Maintain order book depth and spread
 * - Trade Execution: Execute matched trades and update balances
 * - Market Data Generation: Produce real-time market data feeds
 *
 * Note: This class focuses purely on matching logic. Persistence is handled by the service layer.
 */
@Service
@RequiredArgsConstructor
public class MatchingEngine {
    
    // Map of symbol -> OrderBook
    private final Map<String, OrderBook> orderBooks = new ConcurrentHashMap<>();

    /**
     * Process a new order through the matching engine
     *
     * Process flow:
     * 1. Validate order
     * 2. Get or create order book for symbol
     * 3. Process order through order book (matching + insertion)
     * 4. Return matching result for persistence by calling service
     *
     * @param order The order to process
     * @return MatchingResult containing trades and all modified orders
     */
    public MatchingResult processOrder(Order order) {
        // 1. Validate order
        if (!validateOrder(order)) {
            order.setState(OrderState.REJECTED);
            return new MatchingResult(List.of(), Set.of(order));
        }
        
        // 2. Get order book for symbol
        OrderBook orderBook = getOrCreateOrderBook(order.getSymbol());
        
        // 3. Process order (match + add to book) - in-memory operations only
        // Return result for persistence by calling service
        // Note: Persistence is now handled by the calling service layer
        return orderBook.addOrder(order);
    }
    
    /**
     * Cancel an existing order
     * 
     * @param symbol Trading symbol
     * @param orderId Order ID to cancel
     * @return CancelResult with cancellation details
     */
    public backend.dto.result.CancelResult cancelOrder(String symbol, UUID orderId) {
        OrderBook orderBook = orderBooks.get(symbol);
        if (orderBook == null) {
            return backend.dto.result.CancelResult.failure("Order book not found for symbol: " + symbol);
        }
        
        // In-memory cancellation only
        // Note: Persistence is now handled by the calling service layer
        return orderBook.cancelOrder(orderId);
    }    /**
     * Modify an existing order
     * 
     * @param symbol Trading symbol
     * @param orderId Order ID to modify
     * @param newPrice New price (null to keep current)
     * @param newQuantity New quantity (null to keep current)
     * @return ModifyResult with modification details and any trades generated
     */
    public backend.dto.result.ModifyResult modifyOrder(String symbol, UUID orderId,
                              java.math.BigDecimal newPrice, java.math.BigDecimal newQuantity) {
        
        OrderBook orderBook = orderBooks.get(symbol);
        if (orderBook == null) {
            return backend.dto.result.ModifyResult.failure("Order book not found for symbol: " + symbol);
        }

        // Process modification which may generate trades
        backend.dto.result.ModifyResult result = orderBook.modifyOrder(orderId, newPrice, newQuantity);
        
        // TODO: Persist trades and order state changes
        // TODO: Generate market data updates
        
        return result;
    }    /**
     * Get current order book snapshot for a symbol
     * 
     * @param symbol Trading symbol
     * @return Order book snapshot or null if symbol not found
     */
    public OrderBookSnapshot getOrderBookSnapshot(String symbol) {
        OrderBook orderBook = orderBooks.get(symbol);
        if (orderBook == null) {
            return null;
        }
        
        return orderBook.getSnapshot();
    }
    
    /**
     * Get or create order book for a trading symbol
     */
    private OrderBook getOrCreateOrderBook(String symbol) {
        // Get or create order book
        return orderBooks.computeIfAbsent(symbol, OrderBook::new);
    }
    
    /**
     * Validate incoming order
     * TODO: Implement comprehensive order validation
     * 
     * Business validation checks:
     * - Quantities are positive and within limits
     * - Prices are valid for order type
     * - Symbol is supported
     * - User has sufficient balance (future)
     * - Risk management checks (future)
     * 
     * @param order Order to validate
     * @return true if valid, false otherwise
     */
    private boolean validateOrder(Order order) {
        // TODO: Implement validation logic
                
        // Quantity must be positive
        if (order.getQuantity().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        // Limit orders must have a price
        if (order.getType() == backend.model.OrderType.LIMIT && order.getPrice() == null) {
            return false;
        }
        
        // Price must be positive (if present)
        if (order.getPrice() != null && order.getPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        // TODO: Add more business validations:
        // - Symbol validation against supported symbols
        // - Minimum/maximum order size checks
        // - Market hours validation
        // - Risk management checks
        
        return true;
    }
    
    /**
     * Get matching engine statistics
     * TODO: Implement statistics collection
     */
    public MatchingEngineStats getStats() {
        // TODO: Return statistics like:
        // - Total orders processed
        // - Total trades executed
        // - Total volume
        // - Active order books
        // - Performance metrics
        
        return new MatchingEngineStats(
            orderBooks.size(),
            0L, // TODO: total orders
            0L, // TODO: total trades
            java.math.BigDecimal.ZERO // TODO: total volume
        );
    }
    
    /**
     * Get all active trading symbols
     */
    public java.util.Set<String> getActiveSymbols() {
        return orderBooks.keySet();
    }
}
