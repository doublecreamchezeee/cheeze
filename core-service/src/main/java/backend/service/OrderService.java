package backend.service;

import backend.dto.request.ModifyRequest;
import backend.dto.result.MatchingResult;
import backend.model.Order;
import backend.model.Trade;
import backend.repository.OrderRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service layer for order operations
 * 
 * This service handles order-related business logic including:
 * - Order processing and matching
 * - Order state management
 * - Order persistence
 * - Coordination with TradeService for trade handling
 * - Persistence of all modified orders from matching operations
 */
@Service
@Transactional
@AllArgsConstructor
public class OrderService {
    
    private final MatchingEngine matchingEngine;
    private final OrderRepository orderRepository;
    private final TradeService tradeService;

    /**
     * Process an order through the matching engine
     * Handles persistence of both incoming and matched orders
     *
     * @param order Order entity to process
     * @return MatchingResult containing trades and modified orders
     */
    public MatchingResult processOrder(Order order) {
        // 1. Process order through matching engine (in-memory operations)
        MatchingResult result = matchingEngine.processOrder(order);

        // 2. Save all modified orders (both incoming and matched orders)
        if (!result.getModifiedOrders().isEmpty()) {
            orderRepository.saveAll(result.getModifiedOrders());
        }

        // 3. Delegate trade persistence to TradeService
        if (!result.getTrades().isEmpty()) {
            tradeService.saveTrades(result.getTrades());
        }

        return result;
    }
    
    /**
     * Cancel an existing order
     * Handles persistence of the cancelled order
     *
     * @param symbol Trading symbol
     * @param orderId Order ID to cancel
     * @return MatchingResult with the cancelled order
     */
    public boolean cancelOrder(String symbol, UUID orderId) {
        // 1. Cancel order in matching engine (in-memory operation)
        MatchingResult result = matchingEngine.cancelOrder(symbol, orderId);

        // 2. Save the cancelled order if cancellation was successful
        if (!result.getModifiedOrders().isEmpty()) {
            orderRepository.saveAll(result.getModifiedOrders());
        }

        return result.getTrades().isEmpty();
    }
    
    /**
     * Modify an existing order
     * 
     * @param symbol Trading symbol
     * @param orderId Order ID to modify
     * @param modifyRequest New order parameters
     * @return true if modification was successful
     */
    public boolean modifyOrder(String symbol, UUID orderId, ModifyRequest modifyRequest) {
        // 1. Modify order in matching engine (in-memory operation)
        boolean modified = matchingEngine.modifyOrder(
            symbol, 
            orderId, 
            modifyRequest.getNewPrice(), 
            modifyRequest.getNewQuantity()
        );
        
        // 2. If modification successful, update order in database
        if (modified) {
            orderRepository.findById(orderId).ifPresent(order -> {
                if (modifyRequest.getNewPrice() != null) {
                    order.setPrice(modifyRequest.getNewPrice());
                }
                if (modifyRequest.getNewQuantity() != null) {
                    order.setQuantity(modifyRequest.getNewQuantity());
                    order.setRemainingQuantity(modifyRequest.getNewQuantity());
                }
                orderRepository.save(order);
            });
        }
        
        return modified;
    }

    /**
     * Save a single order (utility method)
     * 
     * @param order Order to save
     * @return saved order
     */
    public Order saveOrder(Order order) {
        return orderRepository.save(order);
    }
    
    /**
     * Get all orders for a specific user
     * 
     * @param ownerId User ID
     * @return List of user's orders
     */
    public List<Order> getOrdersByUser(UUID ownerId) {
        return orderRepository.findByOwnerIdOrderByTimestampDesc(ownerId);
    }
    
    /**
     * Get active orders for a specific symbol
     * 
     * @param symbol Trading symbol
     * @return List of active orders
     */
    public List<Order> getActiveOrdersBySymbol(String symbol) {
        return orderRepository.findActiveOrdersBySymbol(symbol);
    }
    
    /**
     * Get active orders for a specific user
     * 
     * @param ownerId User ID
     * @return List of active orders
     */
    public List<Order> getActiveOrdersByUser(UUID ownerId) {
        return orderRepository.findActiveOrdersByOwner(ownerId);
    }
    
    /**
     * Count active orders for a symbol
     * 
     * @param symbol Trading symbol
     * @return Number of active orders
     */
    public long countActiveOrdersBySymbol(String symbol) {
        return orderRepository.countActiveOrdersBySymbol(symbol);
    }
}
