package backend.service;

import backend.model.Order;
import backend.model.OrderSide;
import backend.model.Trade;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * OrderBook class manages the order book for a specific trading symbol
 * 
 * Structure as defined in README:
 * - Buy Side (Bids): Sorted descending by price → best price is max
 * - Sell Side (Asks): Sorted ascending by price → best price is min
 * - At each price level, orders are stored in a FIFO queue (time priority)
 * 
 * OrderBook
 *  ├── Bids: TreeMap<Double, Deque<Order>> (sorted descending)
 *  └── Asks: TreeMap<Double, Deque<Order>> (sorted ascending)
 */
@Component
@Getter
public class OrderBook {
    
    private final String symbol;
    
    // Bids (Buy orders) - sorted descending by price (highest price first)
    private final NavigableMap<BigDecimal, Deque<Order>> bids;
    
    // Asks (Sell orders) - sorted ascending by price (lowest price first)
    private final NavigableMap<BigDecimal, Deque<Order>> asks;
    
    // Quick lookup for orders by ID
    private final Map<UUID, Order> orderIndex;
    
    public OrderBook(String symbol) {
        this.symbol = symbol;
        // Bids: descending order (highest price first)
        this.bids = new ConcurrentSkipListMap<>(Collections.reverseOrder());
        // Asks: ascending order (lowest price first)
        this.asks = new ConcurrentSkipListMap<>();
        this.orderIndex = new ConcurrentHashMap<>();
    }
    
    /**
     * Add a new order to the order book
     * TODO: Implement order insertion logic
     * 
     * Process:
     * 1. Try to match with existing orders first
     * 2. If not fully matched, add remaining quantity to order book
     * 3. Maintain price-time priority
     * 
     * @param order The order to add
     * @return List of trades generated from matching
     */
    public List<Trade> addOrder(Order order) {
        
        // TODO: Implement matching logic
        // 1. Try to match against opposite side
        trades = matchOrder(order);

        // 2. Generate trades for matches
        // 3. Add remaining quantity to order book if needed
        
        return trades;
    }
    
    /**
     * Try to match an order against the opposite side of the order book
     * TODO: Implement matching algorithm
     * 
     * @param order The order to match
     * @return List of trades generated
     */
    private List<Trade> matchOrder(Order order) {
        List<Trade> trades = new ArrayList<>();
        
        // TODO: Implement price-time priority matching
        NavigableMap<BigDecimal, Deque<Order>> orderBook = order.getSide() == OrderSide.BUY ? asks : bids;
        BigDecimal bestPrice = order.getSide() == OrderSide.BUY ? getBestAsk() : getBestBid();

        if (order.getType() == OrderType.MARKET) {
            // Market order: match against best price
            while (!order.isFilled() && bestPrice != null) {
                Deque<Order> ordersAtPrice = orderBook.get(bestPrice);
                Order matchingOrder = ordersAtPrice.pollFirst();
                
            }
        }
        // Continue until order is fully filled or no more matches possible
        
        return trades;
    }

    /**
     * Add remaining order quantity to the order book
     * TODO: Implement order book insertion
     * 
     * @param order The order with remaining quantity
     */
    private void addToOrderBook(Order order) {
        // TODO: Add order to appropriate side (bids or asks)
        // Maintain price-time priority within each price level
        
        if (order.getSide() == OrderSide.BUY) {
            // Add to bids
            // TODO: Implement
        } else {
            // Add to asks
            // TODO: Implement
        }
        
        // Add to order index for quick lookup
        orderIndex.put(order.getId(), order);
    }
    
    /**
     * Cancel an order from the order book
     * TODO: Implement order cancellation
     * 
     * @param orderId The ID of the order to cancel
     * @return true if order was found and cancelled, false otherwise
     */
    public boolean cancelOrder(UUID orderId) {
        // TODO: 
        // 1. Find order in orderIndex
        // 2. Remove from appropriate side (bids/asks)
        // 3. Update order state to CANCELLED
        // 4. Clean up empty price levels
        
        return false;
    }
    
    /**
     * Modify an existing order (price or quantity change)
     * TODO: Implement order modification
     * 
     * @param orderId The ID of the order to modify
     * @param newPrice New price (null to keep current)
     * @param newQuantity New quantity (null to keep current)
     * @return true if modification successful
     */
    public boolean modifyOrder(UUID orderId, BigDecimal newPrice, BigDecimal newQuantity) {
        // TODO: As per README - remove current order, add new order with updated values
        // This maintains time priority correctly (new timestamp)
        
        return false;
    }
    
    /**
     * Get the best bid (highest buy price)
     */
    public BigDecimal getBestBid() {
        return bids.isEmpty() ? null : bids.firstKey();
    }
    
    /**
     * Get the best ask (lowest sell price)
     */
    public BigDecimal getBestAsk() {
        return asks.isEmpty() ? null : asks.firstKey();
    }
    
    /**
     * Get the bid-ask spread
     */
    public BigDecimal getSpread() {
        BigDecimal bestBid = getBestBid();
        BigDecimal bestAsk = getBestAsk();
        
        if (bestBid == null || bestAsk == null) {
            return null;
        }
        
        return bestAsk.subtract(bestBid);
    }
    
    /**
     * Get order book depth (number of price levels)
     */
    public int getDepth() {
        return bids.size() + asks.size();
    }
    
    /**
     * Get total volume on bid side
     */
    public BigDecimal getTotalBidVolume() {
        // TODO: Calculate total volume across all bid price levels
        return BigDecimal.ZERO;
    }
    
    /**
     * Get total volume on ask side
     */
    public BigDecimal getTotalAskVolume() {
        // TODO: Calculate total volume across all ask price levels
        return BigDecimal.ZERO;
    }
    
    /**
     * Get order book snapshot for market data
     * TODO: Return structured representation of current order book state
     */
    public OrderBookSnapshot getSnapshot() {
        // TODO: Create snapshot with current bids, asks, and market data
        return null;
    }
    
    /**
     * Validate order book consistency
     * TODO: Implement validation logic
     * 
     * Checks:
     * - No orders with zero quantity
     * - Proper price sorting
     * - No duplicate order IDs
     * - Order index consistency
     */
    public boolean isValid() {
        // TODO: Implement consistency checks
        return true;
    }
    
    // Helper methods for accessing order book state
    public int getOrderCount() { return orderIndex.size(); }
}
