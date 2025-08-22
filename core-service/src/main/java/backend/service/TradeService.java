package backend.service;

import backend.model.Trade;
import backend.repository.TradeRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Service layer for trade operations
 * 
 * This service handles trade-related business logic including:
 * - Trade persistence
 * - Trade history queries
 * - Market data generation from trades
 * - Trade analytics
 */
@Service
@Transactional
@AllArgsConstructor
public class TradeService {
    
    private final TradeRepository tradeRepository;

    /**
     * Save a single trade
     * 
     * @param trade Trade to save
     * @return saved trade
     */
    public Trade saveTrade(Trade trade) {
        return tradeRepository.save(trade);
    }
    
    /**
     * Save multiple trades (bulk operation)
     * 
     * @param trades Trades to save
     * @return saved trades
     */
    public List<Trade> saveTrades(List<Trade> trades) {
        if (trades == null || trades.isEmpty()) {
            return List.of();
        }
        return tradeRepository.saveAll(trades);
    }
    
    /**
     * Get all trades for a specific symbol
     * 
     * @param symbol Trading symbol
     * @return List of trades ordered by timestamp desc
     */
    public List<Trade> getTradesBySymbol(String symbol) {
        return tradeRepository.findBySymbolOrderByTimestampDesc(symbol);
    }
    
    /**
     * Get recent trades for a symbol
     * 
     * @param symbol Trading symbol
     * @param since Timestamp to get trades since
     * @return List of recent trades
     */
    public List<Trade> getRecentTradesBySymbol(String symbol, Instant since) {
        return tradeRepository.findRecentTradesBySymbol(symbol, since);
    }
    
    /**
     * Get trades for a specific user
     * 
     * @param userId User ID
     * @return List of user's trades
     */
    public List<Trade> getTradesByUser(UUID userId) {
        return tradeRepository.findTradesByUser(userId);
    }
    
    /**
     * Calculate total volume for a symbol in a time period
     * 
     * @param symbol Trading symbol
     * @param start Start time
     * @param end End time
     * @return Total volume traded
     */
    public BigDecimal calculateVolumeBySymbolAndPeriod(String symbol, Instant start, Instant end) {
        BigDecimal volume = tradeRepository.calculateVolumeBySymbolAndPeriod(symbol, start, end);
        return volume != null ? volume : BigDecimal.ZERO;
    }
    
    /**
     * Get the last trade price for a symbol
     * 
     * @param symbol Trading symbol
     * @return Last trade price or null if no trades exist
     */
    public BigDecimal getLastTradePriceBySymbol(String symbol) {
        return tradeRepository.getLastTradePriceBySymbol(symbol);
    }
    
    /**
     * Count trades for a symbol in a time period
     * 
     * @param symbol Trading symbol
     * @param start Start time
     * @param end End time
     * @return Number of trades
     */
    public long countTradesBySymbolAndPeriod(String symbol, Instant start, Instant end) {
        return tradeRepository.countTradesBySymbolAndPeriod(symbol, start, end);
    }
    
    /**
     * Get OHLC (Open, High, Low, Close) data for a symbol in a time period
     * 
     * @param symbol Trading symbol
     * @param start Start time
     * @param end End time
     * @return OHLC data
     */
    public TradeRepository.OHLCData getOHLCBySymbolAndPeriod(String symbol, Instant start, Instant end) {
        return tradeRepository.getOHLCBySymbolAndPeriod(symbol, start, end);
    }
    
    /**
     * Get latest trades for market data feed
     * Used for real-time market data updates
     * 
     * @param symbol Trading symbol
     * @param limit Maximum number of trades to return
     * @return Latest trades
     */
    public List<Trade> getLatestTradesForMarketData(String symbol, int limit) {
        // For now, get recent trades from last minute
        Instant oneMinuteAgo = Instant.now().minusSeconds(60);
        List<Trade> recentTrades = getRecentTradesBySymbol(symbol, oneMinuteAgo);
        
        // Return limited number of most recent trades
        return recentTrades.stream()
                .limit(limit)
                .toList();
    }
    
    /**
     * Calculate trading statistics for a symbol
     * 
     * @param symbol Trading symbol
     * @param period Time period to calculate stats for
     * @return Trading statistics
     */
    public TradingStats calculateTradingStats(String symbol, Instant period) {
        Instant now = Instant.now();
        
        long tradeCount = countTradesBySymbolAndPeriod(symbol, period, now);
        BigDecimal volume = calculateVolumeBySymbolAndPeriod(symbol, period, now);
        BigDecimal lastPrice = getLastTradePriceBySymbol(symbol);
        TradeRepository.OHLCData ohlc = getOHLCBySymbolAndPeriod(symbol, period, now);
        
        return new TradingStats(symbol, tradeCount, volume, lastPrice, ohlc);
    }
    
    /**
     * Trading statistics data class
     */
    public record TradingStats(
        String symbol,
        long tradeCount,
        BigDecimal volume,
        BigDecimal lastPrice,
        TradeRepository.OHLCData ohlc
    ) {}
}
