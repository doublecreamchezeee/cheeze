package backend.controller;

import backend.dto.request.ModifyRequest;
import backend.dto.request.OrderRequest;
import backend.dto.response.CancelResponse;
import backend.dto.response.ModifyResponse;
import backend.dto.response.OrderResponse;
import backend.dto.result.MatchingResult;
import backend.mapper.OrderMapper;
import backend.model.Order;
import backend.model.Trade;
import backend.service.MatchingEngine;
import backend.service.MatchingEngineStats;
import backend.service.OrderBookSnapshot;
import backend.service.OrderService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
@AllArgsConstructor
public class MatchingEngineController {
    
    private final MatchingEngine matchingEngine;
    private final OrderService orderService;
    private final OrderMapper orderMapper;

    /**
     * Submit a new order
     * 
     * @param orderRequest Order details from client
     * @return Order confirmation and any immediate trades
     */
    @PostMapping("/orders")
    public ResponseEntity<OrderResponse> submitOrder(@Valid @RequestBody OrderRequest orderRequest) {
        try {
            // Convert DTO to entity
            Order order = orderMapper.toOrder(orderRequest);
            
            // Service handles pure business logic
            MatchingResult matchingResult = orderService.processOrder(order);
            
            // Convert result to response DTO using MapStruct
            OrderResponse response = orderMapper.toOrderResponse(order, matchingResult.getTrades());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            // Return 500 for unexpected errors
            return ResponseEntity.internalServerError().build();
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
        
        backend.dto.result.CancelResult result = orderService.cancelOrder(symbol, orderId);
        
        return ResponseEntity.ok(new CancelResponse(orderId, result.isSuccess(), result.getReason()));
    }
    
    /**
     * Modify an existing order
     * 
     * @param symbol Trading symbol
     * @param orderId Order ID to modify
     * @param modifyRequest Modification details
     * @return Modification result with any generated trades
     */
    @PatchMapping("/orders/{symbol}/{orderId}")
    public ResponseEntity<ModifyResponse> modifyOrder(
            @PathVariable String symbol,
            @PathVariable UUID orderId,
            @Valid @RequestBody ModifyRequest modifyRequest) {
        
        try {
            backend.dto.result.ModifyResult result = orderService.modifyOrder(symbol, orderId, modifyRequest);
            
            // Create response with detailed information
            ModifyResponse response = new ModifyResponse(
                orderId, 
                result.isSuccess(), 
                result.getTrades(),
                result.getReason()
            );
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            // Return 500 for unexpected errors
            return ResponseEntity.internalServerError().build();
        }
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
}
