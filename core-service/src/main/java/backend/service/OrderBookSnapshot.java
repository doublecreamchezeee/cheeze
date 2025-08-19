package backend.service;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.Map;

/**
 * OrderBookSnapshot represents a point-in-time view of the order book
 * Used for market data generation and API responses
 */
@Getter
public class OrderBookSnapshot {
    
    private final String symbol;
    private final Map<BigDecimal, BigDecimal> bids; // price -> total quantity
    private final Map<BigDecimal, BigDecimal> asks; // price -> total quantity
    private final BigDecimal bestBid;
    private final BigDecimal bestAsk;
    private final BigDecimal spread;
    private final long timestamp;
    
    public OrderBookSnapshot(String symbol, Map<BigDecimal, BigDecimal> bids, 
                           Map<BigDecimal, BigDecimal> asks, BigDecimal bestBid, 
                           BigDecimal bestAsk, BigDecimal spread) {
        this.symbol = symbol;
        this.bids = bids;
        this.asks = asks;
        this.bestBid = bestBid;
        this.bestAsk = bestAsk;
        this.spread = spread;
        this.timestamp = System.currentTimeMillis();
    }
}
