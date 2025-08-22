package backend.controller;

import backend.dto.response.TradeResponse;
import backend.mapper.TradeMapper;
import backend.model.Trade;
import backend.service.TradeService;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Trade operations
 * 
 * Provides endpoints for:
 * - Trade history retrieval
 * - Market data based on trades
 * - Trading statistics
 * - User trade history
 */
@RestController
@RequestMapping("/api/v1/trades")
@AllArgsConstructor
public class TradeController {
    
    private final TradeService tradeService;
    private final TradeMapper tradeMapper;

    /**
     * Get all trades for a specific symbol
     * 
     * @param symbol Trading symbol
     * @return List of trades
     */
    @GetMapping("/symbol/{symbol}")
    public ResponseEntity<List<TradeResponse>> getTradesBySymbol(@PathVariable String symbol) {
        List<Trade> trades = tradeService.getTradesBySymbol(symbol);
        List<TradeResponse> tradeResponses = tradeMapper.toTradeResponseList(trades);
        return ResponseEntity.ok(tradeResponses);
    }
    
    /**
     * Get recent trades for a symbol
     * 
     * @param symbol Trading symbol
     * @param since Timestamp to get trades since (ISO format)
     * @return List of recent trades
     */
    @GetMapping("/symbol/{symbol}/recent")
    public ResponseEntity<List<TradeResponse>> getRecentTradesBySymbol(
            @PathVariable String symbol,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant since) {
        
        List<Trade> trades = tradeService.getRecentTradesBySymbol(symbol, since);
        List<TradeResponse> tradeResponses = tradeMapper.toTradeResponseList(trades);
        return ResponseEntity.ok(tradeResponses);
    }
    
    /**
     * Get trades for a specific user
     * 
     * @param userId User ID
     * @return List of user's trades
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TradeResponse>> getTradesByUser(@PathVariable UUID userId) {
        List<Trade> trades = tradeService.getTradesByUser(userId);
        List<TradeResponse> tradeResponses = tradeMapper.toTradeResponseList(trades);
        return ResponseEntity.ok(tradeResponses);
    }
    
    /**
     * Get the last trade price for a symbol
     * 
     * @param symbol Trading symbol
     * @return Last trade price
     */
    @GetMapping("/symbol/{symbol}/last-price")
    public ResponseEntity<BigDecimal> getLastTradePriceBySymbol(@PathVariable String symbol) {
        BigDecimal lastPrice = tradeService.getLastTradePriceBySymbol(symbol);
        
        if (lastPrice == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(lastPrice);
    }
    
    /**
     * Get trading volume for a symbol in a time period
     * 
     * @param symbol Trading symbol
     * @param start Start time (ISO format)
     * @param end End time (ISO format)
     * @return Total trading volume
     */
    @GetMapping("/symbol/{symbol}/volume")
    public ResponseEntity<BigDecimal> getVolumeBySymbolAndPeriod(
            @PathVariable String symbol,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant end) {
        
        BigDecimal volume = tradeService.calculateVolumeBySymbolAndPeriod(symbol, start, end);
        return ResponseEntity.ok(volume);
    }
    
    /**
     * Get trade count for a symbol in a time period
     * 
     * @param symbol Trading symbol
     * @param start Start time (ISO format)
     * @param end End time (ISO format)
     * @return Number of trades
     */
    @GetMapping("/symbol/{symbol}/count")
    public ResponseEntity<Long> getTradeCountBySymbolAndPeriod(
            @PathVariable String symbol,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant end) {
        
        long count = tradeService.countTradesBySymbolAndPeriod(symbol, start, end);
        return ResponseEntity.ok(count);
    }
    
    /**
     * Get OHLC data for a symbol in a time period
     * 
     * @param symbol Trading symbol
     * @param start Start time (ISO format)
     * @param end End time (ISO format)
     * @return OHLC data
     */
    @GetMapping("/symbol/{symbol}/ohlc")
    public ResponseEntity<OHLCResponse> getOHLCBySymbolAndPeriod(
            @PathVariable String symbol,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant end) {
        
        var ohlcData = tradeService.getOHLCBySymbolAndPeriod(symbol, start, end);
        
        if (ohlcData == null) {
            return ResponseEntity.notFound().build();
        }
        
        OHLCResponse response = new OHLCResponse(
            symbol,
            ohlcData.getOpen(),
            ohlcData.getHigh(),
            ohlcData.getLow(),
            ohlcData.getClose(),
            start,
            end
        );
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get trading statistics for a symbol
     * 
     * @param symbol Trading symbol
     * @param period Period to calculate stats for (default: 24 hours ago)
     * @return Trading statistics
     */
    @GetMapping("/symbol/{symbol}/stats")
    public ResponseEntity<TradingStatsResponse> getTradingStats(
            @PathVariable String symbol,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant period) {
        
        // Default to 24 hours ago if period not specified
        Instant statsPeriod = period != null ? period : Instant.now().minusSeconds(24 * 60 * 60);
        
        TradeService.TradingStats stats = tradeService.calculateTradingStats(symbol, statsPeriod);
        
        TradingStatsResponse response = new TradingStatsResponse(
            stats.symbol(),
            stats.tradeCount(),
            stats.volume(),
            stats.lastPrice(),
            stats.ohlc() != null ? new OHLCResponse(
                symbol,
                stats.ohlc().getOpen(),
                stats.ohlc().getHigh(),
                stats.ohlc().getLow(),
                stats.ohlc().getClose(),
                statsPeriod,
                Instant.now()
            ) : null
        );
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get latest trades for market data feed
     * 
     * @param symbol Trading symbol
     * @param limit Maximum number of trades to return (default: 50)
     * @return Latest trades
     */
    @GetMapping("/symbol/{symbol}/latest")
    public ResponseEntity<List<TradeResponse>> getLatestTradesForMarketData(
            @PathVariable String symbol,
            @RequestParam(defaultValue = "50") int limit) {
        
        List<Trade> trades = tradeService.getLatestTradesForMarketData(symbol, limit);
        List<TradeResponse> tradeResponses = tradeMapper.toTradeResponseList(trades);
        return ResponseEntity.ok(tradeResponses);
    }
    
    /**
     * OHLC response DTO
     */
    public record OHLCResponse(
        String symbol,
        BigDecimal open,
        BigDecimal high,
        BigDecimal low,
        BigDecimal close,
        Instant startTime,
        Instant endTime
    ) {}
    
    /**
     * Trading statistics response DTO
     */
    public record TradingStatsResponse(
        String symbol,
        long tradeCount,
        BigDecimal volume,
        BigDecimal lastPrice,
        OHLCResponse ohlc
    ) {}
}
