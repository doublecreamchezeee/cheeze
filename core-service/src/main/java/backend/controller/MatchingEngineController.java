package backend.controller;

import backend.dto.request.ModifyRequest;
import backend.dto.request.OrderRequest;
import backend.dto.response.CancelResponse;
import backend.dto.response.ModifyResponse;
import backend.dto.response.OrderResponse;
import backend.model.Order;
import backend.model.Trade;
import backend.service.MatchingEngine;
import backend.service.MatchingEngineStats;
import backend.service.OrderBookSnapshot;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * REST Controller for the Matching Engine API
 * 
 * Provides endpoints for:
 * - Order submission
 * - Order cancellation
 * - Order modification
 * - Market data retrieval
 * - System statistics
 */
@RestController
@RequestMapping("/api/v1")
public class MatchingEngineController {
    
    private final MatchingEngine matchingEngine;
    
    @Autowired
    public MatchingEngineController(MatchingEngine matchingEngine) {
        this.matchingEngine = matchingEngine;
    }
    
    /**
     * Submit a new order
     * TODO: Implement complete order submission endpoint
     * 
     * @param orderRequest Order details from client
     * @return Order confirmation and any immediate trades
     */
    @PostMapping("/orders")
    public ResponseEntity<OrderResponse> submitOrder(@RequestBody OrderRequest orderRequest) {
        try {
            // TODO: Convert OrderRequest to Order entity
            Order order = convertToOrder(orderRequest);
            
            // Process order through matching engine
            List<Trade> trades = matchingEngine.processOrder(order);
            
            // TODO: Convert to response format
            OrderResponse response = new OrderResponse(
                order.getId(),
                order.getState(),
                trades
            );
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            // TODO: Proper error handling and logging
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Cancel an existing order
     * 
     * @param symbol Trading symbol
     * @param orderId Order ID to cancel
     * @return Cancellation result
     */
    @DeleteMapping("/orders/{symbol}/{orderId}")
    public ResponseEntity<CancelResponse> cancelOrder(
            @PathVariable String symbol,
            @PathVariable UUID orderId) {
        
        boolean success = matchingEngine.cancelOrder(symbol, orderId);
        
        return ResponseEntity.ok(new CancelResponse(orderId, success));
    }
    
    /**
     * Modify an existing order
     * TODO: Implement order modification endpoint
     * 
     * @param symbol Trading symbol
     * @param orderId Order ID to modify
     * @param modifyRequest Modification details
     * @return Modification result
     */
    @PatchMapping("/orders/{symbol}/{orderId}")
    public ResponseEntity<ModifyResponse> modifyOrder(
            @PathVariable String symbol,
            @PathVariable UUID orderId,
            @RequestBody ModifyRequest modifyRequest) {
        
        boolean success = matchingEngine.modifyOrder(
            symbol, 
            orderId, 
            modifyRequest.getNewPrice(), 
            modifyRequest.getNewQuantity()
        );
        
        return ResponseEntity.ok(new ModifyResponse(orderId, success));
    }
    
    /**
     * Get order book snapshot for a symbol
     * 
     * @param symbol Trading symbol
     * @return Current order book state
     */
    @GetMapping("/orderbook/{symbol}")
    public ResponseEntity<OrderBookSnapshot> getOrderBook(@PathVariable String symbol) {
        OrderBookSnapshot snapshot = matchingEngine.getOrderBookSnapshot(symbol);
        
        if (snapshot == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(snapshot);
    }
    
    /**
     * Get all active trading symbols
     * 
     * @return List of active symbols
     */
    @GetMapping("/symbols")
    public ResponseEntity<Set<String>> getActiveSymbols() {
        return ResponseEntity.ok(matchingEngine.getActiveSymbols());
    }
    
    /**
     * Get matching engine statistics
     * 
     * @return Engine performance and volume statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<MatchingEngineStats> getStats() {
        return ResponseEntity.ok(matchingEngine.getStats());
    }
    
    /**
     * Convert OrderRequest DTO to Order entity
     * TODO: Implement proper conversion with validation
     */
    private Order convertToOrder(OrderRequest request) {
        // TODO: Add proper validation and conversion
        return new Order(
            request.getSymbol(),
            request.getSide(),
            request.getType(),
            request.getPrice(),
            request.getQuantity(),
            request.getOwnerId()
        );
    }
}
