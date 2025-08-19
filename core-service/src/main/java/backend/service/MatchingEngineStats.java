package backend.service;

import lombok.Getter;

import java.math.BigDecimal;

/**
 * Statistics class for the Matching Engine
 */
@Getter
public class MatchingEngineStats {
    
    private final int activeOrderBooks;
    private final long totalOrdersProcessed;
    private final long totalTradesExecuted;
    private final BigDecimal totalVolumeTraded;
    
    public MatchingEngineStats(int activeOrderBooks, long totalOrdersProcessed, 
                              long totalTradesExecuted, BigDecimal totalVolumeTraded) {
        this.activeOrderBooks = activeOrderBooks;
        this.totalOrdersProcessed = totalOrdersProcessed;
        this.totalTradesExecuted = totalTradesExecuted;
        this.totalVolumeTraded = totalVolumeTraded;
    }
}
