package backend.service;

import backend.dto.result.MatchingResult;
import backend.model.Order;
import backend.model.OrderSide;
import backend.model.OrderType;
import backend.model.Trade;
import lombok.Getter;
import lombok.Setter;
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
@Setter
public class OrderBook {

    private final String symbol;

    // Bids (Buy orders) - sorted descending by price (highest price first)
    private final NavigableMap<BigDecimal, Deque<Order>> bids;

    // Asks (Sell orders) - sorted ascending by price (lowest price first)
    private final NavigableMap<BigDecimal, Deque<Order>> asks;

    // Quick lookup for orders by ID
    private final Map<UUID, Order> orderIndex;

    public OrderBook() {
        this.symbol = "";
        // Bids: descending order (highest price first)
        this.bids = new ConcurrentSkipListMap<>(Collections.reverseOrder());
        // Asks: ascending order (lowest price first)
        this.asks = new ConcurrentSkipListMap<>();
        this.orderIndex = new ConcurrentHashMap<>();
    }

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
     *
     * Process:
     * 1. Validate order (LIMIT orders must have price)
     * 2. Try to match with existing orders first
     * 3. If not fully matched, add remaining quantity to order book
     * 4. Maintain price-time priority
     *
     * @param order The order to add
     * @return MatchingResult containing trades and all modified orders
     */
    public MatchingResult addOrder(Order order) {
        // Validate order before processing
        if (!isValidOrder(order)) {
            order.cancel();
            return new MatchingResult(new ArrayList<>(), Set.of(order));
        }

        // Track all modified orders (including the incoming one)
        Set<Order> modifiedOrders = new HashSet<>();
        modifiedOrders.add(order); // Incoming order is always considered modified

        // 1. Try to match against opposite side first
        List<Trade> trades = matchOrder(order, modifiedOrders);

        // 2. Handle remaining quantity based on order type
        if (!order.isFilled()) {
            if (order.getType() == OrderType.MARKET) {
                // MARKET orders: Cancel any remaining unfilled quantity
                // Market orders should never be added to the order book
                order.cancel();
            } else {
                // LIMIT orders: Add remaining quantity to order book
                addToOrderBook(order);
            }
        }

        return new MatchingResult(trades, modifiedOrders);
    }

    /**
     * Try to match an order against the opposite side of the order book
     * Supports both MARKET and LIMIT order matching with price-time priority
     *
     * @param order The order to match
     * @param modifiedOrders Set to track all orders that get modified during matching
     * @return List of trades generated
     */
    private List<Trade> matchOrder(Order order, Set<Order> modifiedOrders) {
        List<Trade> trades = new ArrayList<>();

        // Get the opposite order book side for matching
        NavigableMap<BigDecimal, Deque<Order>> oppositeBook = getOppositeOrderBook(order.getSide());

        // Continue matching until order is filled or no more matches available
        while (!order.isFilled() && !oppositeBook.isEmpty()) {
            BigDecimal bestPrice = getBestPrice(order.getSide());
            if (bestPrice == null || !canMatchAtPrice(order, bestPrice)) {
                break; // No more matching opportunities
            }

            Deque<Order> ordersAtPrice = oppositeBook.get(bestPrice);
            if (ordersAtPrice == null || ordersAtPrice.isEmpty()) {
                oppositeBook.remove(bestPrice);
                continue;
            }

            // Execute trades at this price level
            Trade trade = executeTradeAtPrice(order, ordersAtPrice, bestPrice, modifiedOrders);
            if (trade != null) {
                trades.add(trade);
            }

            // Clean up empty price level
            if (ordersAtPrice.isEmpty()) {
                oppositeBook.remove(bestPrice);
            }
        }

        return trades;
    }

    /**
     * Execute a trade between incoming order and orders at specific price level
     */
    private Trade executeTradeAtPrice(Order incomingOrder, Deque<Order> ordersAtPrice,
                                     BigDecimal price, Set<Order> modifiedOrders) {
        Order matchingOrder = ordersAtPrice.pollFirst();
        if (matchingOrder == null || !matchingOrder.isActive()) {
            return null;
        }

        // Calculate execution quantity
        BigDecimal executionQuantity = incomingOrder.getRemainingQuantity()
            .min(matchingOrder.getRemainingQuantity());

        // Execute both orders
        incomingOrder.execute(executionQuantity);
        matchingOrder.execute(executionQuantity);

        // Track the modified matching order
        modifiedOrders.add(matchingOrder);

        // Put partially filled matching order back to front of queue
        if (!matchingOrder.isFilled()) {
            ordersAtPrice.offerFirst(matchingOrder);
        } else {
            // Remove filled order from index
            orderIndex.remove(matchingOrder.getId());
        }

        // Create and return trade
        Order buyOrder = incomingOrder.getSide() == OrderSide.BUY ? incomingOrder : matchingOrder;
        Order sellOrder = incomingOrder.getSide() == OrderSide.BUY ? matchingOrder : incomingOrder;

        return new Trade().createTradeFromOrders(buyOrder, sellOrder, price);
    }

    /**
     * Add remaining order quantity to the order book
     *
     * @param order The order with remaining quantity
     */
    private void addToOrderBook(Order order) {
        NavigableMap<BigDecimal, Deque<Order>> orderBook = getSideOrderBook(order.getSide());

        if (!orderBook.containsKey(order.getPrice())) {
            // Create a new deque for this price level if it doesn't exist
            orderBook.put(order.getPrice(), new ArrayDeque<>());
        }

        // Add order to the price level queue (FIFO for time priority)
        orderBook.get(order.getPrice()).offer(order);

        // Add to order index for quick lookup
        orderIndex.put(order.getId(), order);
    }

    /**
     * Cancel an order from the order book
     *
     * @param orderId The ID of the order to cancel
     * @return MatchingResult with the cancelled order
     */
    public MatchingResult cancelOrder(UUID orderId) {
        Order order = orderIndex.remove(orderId);
        if (order != null) {
            // Remove from order book
            NavigableMap<BigDecimal, Deque<Order>> sideBook = getSideOrderBook(order.getSide());
            Deque<Order> ordersAtPrice = sideBook.get(order.getPrice());
            if (ordersAtPrice != null) {
                ordersAtPrice.remove(order);
                // Clean up empty price level
                if (ordersAtPrice.isEmpty()) {
                    sideBook.remove(order.getPrice());
                }
            }

            // Cancel the order
            order.cancel();
            return new MatchingResult(new ArrayList<>(), Set.of(order));
        }
        return new MatchingResult(new ArrayList<>(), new HashSet<>());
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

    // Helper methods for accessing order book state
    public int getOrderCount() { return orderIndex.size(); }

    // Helper methods for matching side (asks or bids)
    private NavigableMap<BigDecimal, Deque<Order>> getOppositeOrderBook(OrderSide side) {
        return side == OrderSide.BUY ? asks : bids;
    }

    // Helper methods for get side order book (asks or bids)
    private NavigableMap<BigDecimal, Deque<Order>> getSideOrderBook(OrderSide side) {
        return side == OrderSide.BUY ? bids : asks;
    }

    // Helper methods for getting best price in specific side in order book
    private BigDecimal getBestPrice(OrderSide side) {
        return side == OrderSide.BUY ? getBestAsk() : getBestBid();
    }

    // Helper methods for checking if an order can match at a specific price
    private boolean canMatchAtPrice(Order order, BigDecimal price) {
        if (order.getType() == OrderType.MARKET) {
            return true; // Market orders match at any available price
        }

        // LIMIT order matching logic
        return switch (order.getSide()) {
            case BUY -> order.getPrice().compareTo(price) >= 0; // Buy price >= ask price
            case SELL -> order.getPrice().compareTo(price) <= 0; // Sell price <= bid price
        };
    }

    // Helper methods for validating order
    private boolean isValidOrder(Order order) {
        // Check for valid price and quantity
        // boolean isValidPrice = order.getType() != OrderType.LIMIT || order.getPrice() != null;
        // boolean isValidQuantity = order.getQuantity() != null && order.getQuantity().compareTo(BigDecimal.ZERO) > 0;

        // return isValidPrice && isValidQuantity;
        return true; // Placeholder for actual validation logic
    }
}
