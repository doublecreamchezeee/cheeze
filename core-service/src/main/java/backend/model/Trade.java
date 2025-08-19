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
 * Trade Entity representing an executed trade between two orders
 * 
 * When two orders match and execute, a Trade record is created
 * to track the execution details
 */
@Entity
@Table(name = "trades")
@Getter
@Setter
@NoArgsConstructor
public class Trade {
    
    @Id
    private UUID id;
    
    @NotNull
    @Column(nullable = false)
    private String symbol;
    
    @NotNull
    @Column(nullable = false)
    private UUID buyOrderId;
    
    @NotNull
    @Column(nullable = false)
    private UUID sellOrderId;
    
    @NotNull
    @Column(nullable = false)
    private UUID buyerId;
    
    @NotNull
    @Column(nullable = false)
    private UUID sellerId;
    
    @NotNull
    @Positive
    @Column(nullable = false, precision = 19, scale = 8)
    private BigDecimal quantity;
    
    @NotNull
    @Positive
    @Column(nullable = false, precision = 19, scale = 8)
    private BigDecimal price;
    
    @NotNull
    @Column(nullable = false)
    private Instant timestamp;
    
    // Constructor with parameters
    public Trade(String symbol, UUID buyOrderId, UUID sellOrderId, 
                 UUID buyerId, UUID sellerId, BigDecimal quantity, BigDecimal price) {
        this();
        this.symbol = symbol;
        this.buyOrderId = buyOrderId;
        this.sellOrderId = sellOrderId;
        this.buyerId = buyerId;
        this.sellerId = sellerId;
        this.quantity = quantity;
        this.price = price;
    }
    
    // Constructor with default values
    private void initDefaults() {
        this.id = UUID.randomUUID();
        this.timestamp = Instant.now();
    }
    
    public Trade() {
        initDefaults();
    }
    
    /**
     * Calculate the total value of this trade
     * Using Java 21's improved BigDecimal operations
     */
    public BigDecimal getTotalValue() {
        return quantity.multiply(price);
    }
    
    /**
     * Get a formatted string representation of the trade
     */
    public String getFormattedSummary() {
        // Java 21 text blocks for better formatting
        return """
            Trade Summary:
            - Symbol: %s
            - Quantity: %s
            - Price: %s
            - Total Value: %s
            - Timestamp: %s
            """.formatted(symbol, quantity, price, getTotalValue(), timestamp);
    }
}
