package backend.dto.response;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * DTO for trade response data
 */
@Getter
public class TradeResponse {
    private final UUID tradeId;
    private final String symbol;
    private final UUID buyOrderId;
    private final UUID sellOrderId;
    private final UUID buyerId;
    private final UUID sellerId;
    private final BigDecimal quantity;
    private final BigDecimal price;
    private final BigDecimal totalValue;
    private final Instant timestamp;
    
    public TradeResponse(UUID tradeId, String symbol, UUID buyOrderId, UUID sellOrderId,
                        UUID buyerId, UUID sellerId, BigDecimal quantity, BigDecimal price,
                        BigDecimal totalValue, Instant timestamp) {
        this.tradeId = tradeId;
        this.symbol = symbol;
        this.buyOrderId = buyOrderId;
        this.sellOrderId = sellOrderId;
        this.buyerId = buyerId;
        this.sellerId = sellerId;
        this.quantity = quantity;
        this.price = price;
        this.totalValue = totalValue;
        this.timestamp = timestamp;
    }
}
