package backend.service;

import backend.dto.request.ModifyRequest;
import backend.model.Order;
import backend.model.Trade;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Service layer for order operations
 * 
 * This service handles pure business logic for order processing
 * without any DTO/Entity mapping concerns
 */
@Service
@Transactional
public class OrderService {
    
    private final MatchingEngine matchingEngine;
    private final OrderRepository orderRepository;
    
    @Autowired
    public OrderService(MatchingEngine matchingEngine, OrderRepository orderRepository) {
        this.matchingEngine = matchingEngine;
        this.orderRepository = orderRepository;
    }
    
    /**
     * Process an order through the matching engine
     * 
     * @param order Order entity to process
     * @return List of trades executed
     */
    public List<Trade> processOrder(Order order) {
        return matchingEngine.processOrder(order);
    }
    
    /**
     * Cancel an existing order
     * 
     * @param symbol Trading symbol
     * @param orderId Order ID to cancel
     * @return true if cancellation was successful
     */
    public boolean cancelOrder(String symbol, UUID orderId) {
        return matchingEngine.cancelOrder(symbol, orderId);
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
        return matchingEngine.modifyOrder(
            symbol, 
            orderId, 
            modifyRequest.getNewPrice(), 
            modifyRequest.getNewQuantity()
        );
    }

    /**
     * Modify an existing order
     * 
     * @param order Order
     * @return saved order
     */
    public Order saveOrder(Order order) {
        return orderRepository.save(order);
    }
}
