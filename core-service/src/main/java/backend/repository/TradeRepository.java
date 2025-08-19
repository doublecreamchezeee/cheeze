package backend.repository;

import backend.model.Trade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repository interface for Trade entities
 * 
 * Provides data access methods for trade persistence and querying
 * TODO: Implement queries for market data, analytics, and reporting
 */
@Repository
public interface TradeRepository extends JpaRepository<Trade, UUID> {
    
    /**
     * Find all trades for a specific symbol
     * TODO: Used for market data generation and price history
     */
    List<Trade> findBySymbolOrderByTimestampDesc(String symbol);
    
    /**
     * Find recent trades for a symbol (for market data feeds)
     * TODO: Used for real-time market data
     */
    @Query("SELECT t FROM Trade t WHERE t.symbol = :symbol AND t.timestamp >= :since ORDER BY t.timestamp DESC")
    List<Trade> findRecentTradesBySymbol(@Param("symbol") String symbol, @Param("since") Instant since);
    
    /**
     * Find trades for a specific user
     * TODO: Used for user trade history and P&L calculation
     */
    @Query("SELECT t FROM Trade t WHERE t.buyerId = :userId OR t.sellerId = :userId ORDER BY t.timestamp DESC")
    List<Trade> findTradesByUser(@Param("userId") UUID userId);
    
    /**
     * Calculate total volume for a symbol in a time period
     * TODO: Used for market statistics and analytics
     */
    @Query("SELECT SUM(t.quantity) FROM Trade t WHERE t.symbol = :symbol AND t.timestamp BETWEEN :start AND :end")
    BigDecimal calculateVolumeBySymbolAndPeriod(@Param("symbol") String symbol, 
                                               @Param("start") Instant start, 
                                               @Param("end") Instant end);
    
    /**
     * Get the last trade price for a symbol
     * TODO: Used for current market price determination
     */
    @Query("SELECT t.price FROM Trade t WHERE t.symbol = :symbol ORDER BY t.timestamp DESC LIMIT 1")
    BigDecimal getLastTradePriceBySymbol(@Param("symbol") String symbol);
    
    /**
     * Get trade count for a symbol in a time period
     * TODO: Used for market activity metrics
     */
    @Query("SELECT COUNT(t) FROM Trade t WHERE t.symbol = :symbol AND t.timestamp BETWEEN :start AND :end")
    long countTradesBySymbolAndPeriod(@Param("symbol") String symbol, 
                                     @Param("start") Instant start, 
                                     @Param("end") Instant end);
    
    /**
     * Get OHLC (Open, High, Low, Close) data for a symbol in a time period
     * TODO: Used for candlestick chart generation
     */
    @Query("""
        SELECT 
            (SELECT t1.price FROM Trade t1 WHERE t1.symbol = :symbol AND t1.timestamp BETWEEN :start AND :end ORDER BY t1.timestamp ASC LIMIT 1) as open,
            MAX(t.price) as high,
            MIN(t.price) as low,
            (SELECT t2.price FROM Trade t2 WHERE t2.symbol = :symbol AND t2.timestamp BETWEEN :start AND :end ORDER BY t2.timestamp DESC LIMIT 1) as close
        FROM Trade t 
        WHERE t.symbol = :symbol AND t.timestamp BETWEEN :start AND :end
        """)
    OHLCData getOHLCBySymbolAndPeriod(@Param("symbol") String symbol, 
                                     @Param("start") Instant start, 
                                     @Param("end") Instant end);
    
    /**
     * Interface for OHLC query results
     */
    interface OHLCData {
        BigDecimal getOpen();
        BigDecimal getHigh();
        BigDecimal getLow();
        BigDecimal getClose();
    }
}
