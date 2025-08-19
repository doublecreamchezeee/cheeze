package backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Order Entity representing a trading order in the matching engine
 * 
 * This class represents the core order structure as defined in the README:
 * - id: Unique identifier (UUID)
 * - symbol: Trading pair (e.g., BTC/USDT)
 * - side: BUY or SELL
 * - type: LIMIT, MARKET (future: STOP, IOC)
 * - price: Price per unit (nullable for market orders)
 * - quantity: Total amount requested
 * - remainingQuantity: How much is left unfilled
 * - state: Lifecycle state (NEW, PARTIAL_FILLED, FILLED, CANCELLED, REJECTED)
 * - timestamp: For time-priority ordering
 * - ownerId: User ID (for risk & balances later)
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order {
    
    @Id
    private UUID id;
    
    @NotNull
    @Column(nullable = false)
    private String symbol;
    
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderSide side;
    
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderType type;
    
    @Column(precision = 19, scale = 8)
    private BigDecimal price; // Nullable for market orders
    
    @NotNull
    @Positive
    @Column(nullable = false, precision = 19, scale = 8)
    private BigDecimal quantity;
    
    @NotNull
    @Column(nullable = false, precision = 19, scale = 8)
    private BigDecimal remainingQuantity;
    
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderState state;
    
    @NotNull
    @Column(nullable = false)
    private Instant timestamp;
    
    @NotNull
    @Column(nullable = false)
    private UUID ownerId;
    
    // Constructors
    public Order(String symbol, OrderSide side, OrderType type, BigDecimal price, 
                 BigDecimal quantity, UUID ownerId) {
        this();
        this.symbol = symbol;
        this.side = side;
        this.type = type;
        this.price = price;
        this.quantity = quantity;
        this.remainingQuantity = quantity;
        this.ownerId = ownerId;
    }
    
    // Constructor with default values
    private void initDefaults() {
        this.id = UUID.randomUUID();
        this.timestamp = Instant.now();
        this.state = OrderState.NEW;
    }
    
    public Order() {
        initDefaults();
    }
    
    // Business methods
    
    /**
     * Check if this order can match with another order
     * TODO: Implement matching logic based on price-time priority
     * 
     * Rules:
     * - Buy order matches with sell order if buy_price >= sell_price
     * - Sell order matches with buy order if sell_price <= buy_price
     * - Must be different sides (BUY vs SELL)
     * - Must be same symbol
     */
    public boolean canMatchWith(Order other) {
        // TODO: Implement matching rules
        // Example of how this could look with pattern matching:
        /*
        return switch (this.side) {
            case BUY -> other.side == OrderSide.SELL && 
                       this.symbol.equals(other.symbol) &&
                       this.price.compareTo(other.price) >= 0;
            case SELL -> other.side == OrderSide.BUY && 
                        this.symbol.equals(other.symbol) &&
                        this.price.compareTo(other.price) <= 0;
        };
        */
        return false;
    }
    
    /**
     * Execute a partial or full fill of this order
     * TODO: Implement order execution logic
     * 
     * @param executedQuantity The quantity being executed
     * @param executionPrice The price at which execution happens
     */
    public void execute(BigDecimal executedQuantity, BigDecimal executionPrice) {
        // TODO: Implement execution logic
        // - Reduce remainingQuantity
        // - Update state (PARTIAL_FILLED or FILLED)
        // - Validate quantities
    }
    
    /**
     * Cancel this order
     * TODO: Implement order cancellation
     */
    public void cancel() {
        // TODO: Set state to CANCELLED
    }
    
    /**
     * Check if order is completely filled
     */
    public boolean isFilled() {
        return remainingQuantity.compareTo(BigDecimal.ZERO) == 0;
    }
    
    /**
     * Check if order is active (can be matched)
     */
    public boolean isActive() {
        return state == OrderState.NEW || state == OrderState.PARTIAL_FILLED;
    }
}
