package backend.repository;

import backend.model.Order;
import backend.model.OrderState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository interface for Order entities
 * 
 * Provides data access methods for order persistence and querying
 * TODO: Implement custom queries for order book reconstruction and analytics
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {
    
    /**
     * Find all active orders for a specific symbol
     * TODO: Used for order book reconstruction on startup
     */
    @Query("SELECT o FROM Order o WHERE o.symbol = :symbol AND o.state IN ('NEW', 'PARTIAL_FILLED')")
    List<Order> findActiveOrdersBySymbol(@Param("symbol") String symbol);
    
    /**
     * Find all orders for a specific user
     * TODO: Used for user order history and portfolio management
     */
    List<Order> findByOwnerIdOrderByTimestampDesc(UUID ownerId);
    
    /**
     * Find orders by symbol and state
     * TODO: Used for reporting and analytics
     */
    List<Order> findBySymbolAndState(String symbol, OrderState state);
    
    /**
     * Count active orders for a symbol
     * TODO: Used for system monitoring and capacity planning
     */
    @Query("SELECT COUNT(o) FROM Order o WHERE o.symbol = :symbol AND o.state IN ('NEW', 'PARTIAL_FILLED')")
    long countActiveOrdersBySymbol(@Param("symbol") String symbol);
    
    /**
     * Find orders that need to be cancelled (e.g., due to risk management)
     * TODO: Used for automated risk management
     */
    @Query("SELECT o FROM Order o WHERE o.ownerId = :ownerId AND o.state IN ('NEW', 'PARTIAL_FILLED')")
    List<Order> findActiveOrdersByOwner(@Param("ownerId") UUID ownerId);
}
