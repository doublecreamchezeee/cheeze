package backend.service;

import backend.model.Order;
import backend.model.OrderState;
import backend.model.Trade;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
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
 */
@Service
@AllArgsConstructor
public class MatchingEngine {
    
    // Map of symbol -> OrderBook
    private final Map<String, OrderBook> orderBooks;

    public MatchingEngine() {
        this.orderBooks = new ConcurrentHashMap<>();
    }

    /**
     * Process a new order through the matching engine
     * TODO: Implement complete order processing pipeline
     * 
     * Process flow:
     * 1. Validate order
     * 2. Get or create order book for symbol
     * 3. Process order through order book (matching + insertion)
     * 4. Generate market data updates
     * 5. Persist trades and order updates
     * 
     * @param order The order to process
     * @return List of trades generated from this order
     */
    public List<Trade> processOrder(Order order) {
        // 1. Validate order
        if (!validateOrder(order)) {
            order.setState(OrderState.REJECTED);
            return List.of();
        }
        
        // 2. Get order book for symbol
        OrderBook orderBook = getOrCreateOrderBook(order.getSymbol());
        
        // 3. Process order (match + add to book) - in-memory operations only
        List<Trade> trades = orderBook.addOrder(order);
        
        // 4. TODO: Generate market data updates
        // 5. TODO: Persist trades and order state
        // 6. TODO: Update balances (future)
        
        return trades;
    }
    
    /**
     * Cancel an existing order
     * TODO: Implement order cancellation
     * 
     * @param symbol Trading symbol
     * @param orderId Order ID to cancel
     * @return true if cancellation successful
     */
    public boolean cancelOrder(String symbol, UUID orderId) {
        // TODO: 
        // 1. Find order book for symbol
        // 2. Cancel order in order book
        // 3. Generate market data update
        // 4. Persist cancellation
        
        OrderBook orderBook = orderBooks.get(symbol);
        if (orderBook == null) {
            return false;
        }
        
        // In-memory cancellation only
        return orderBook.cancelOrder(orderId);
    }
    
    /**
     * Modify an existing order
     * TODO: Implement order modification
     * 
     * @param symbol Trading symbol
     * @param orderId Order ID to modify
     * @param newPrice New price (null to keep current)
     * @param newQuantity New quantity (null to keep current)
     * @return true if modification successful
     */
    public boolean modifyOrder(String symbol, UUID orderId, 
                              java.math.BigDecimal newPrice, java.math.BigDecimal newQuantity) {
        // TODO: Implement modification logic
        
        OrderBook orderBook = orderBooks.get(symbol);
        if (orderBook == null) {
            return false;
        }
        
        // In-memory modification only
        return orderBook.modifyOrder(orderId, newPrice, newQuantity);
    }
    
    /**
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
