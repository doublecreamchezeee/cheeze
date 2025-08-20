package backend.mapper;

import backend.dto.request.OrderRequest;
import backend.dto.response.OrderResponse;
import backend.model.Order;
import backend.model.Trade;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * MapStruct mapper for Order-related DTOs and entities
 * 
 * This mapper handles conversions between:
 * - OrderRequest DTO -> Order entity
 * - Order entity + Trades -> OrderResponse DTO
 */
@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.ERROR,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    uses = {TradeMapper.class}
)
public abstract class OrderMapper {
    
    @Autowired
    protected TradeMapper tradeMapper;
    
    /**
     * Convert OrderRequest DTO to Order entity
     * 
     * @param orderRequest The request DTO from client
     * @return Order entity ready for processing
     */
    @Mapping(target = "id", ignore = true) // Auto-generated in Order constructor
    @Mapping(target = "remainingQuantity", source = "quantity") // Initially equal to quantity
    @Mapping(target = "state", ignore = true) // Set to NEW in Order constructor
    @Mapping(target = "timestamp", ignore = true) // Auto-generated in Order constructor
    public abstract Order toOrder(OrderRequest orderRequest);
    
    /**
     * Convert Order entity to basic OrderResponse
     * 
     * @param order The order entity
     * @return OrderResponse DTO
     */
    @Mapping(target = "orderId", source = "id")
    @Mapping(target = "trades", ignore = true) // Set separately
    public abstract OrderResponse toOrderResponse(Order order);
    
    /**
     * Convert Order entity and trades to complete OrderResponse
     * 
     * @param order The order entity
     * @param trades List of trades executed for this order
     * @return Complete OrderResponse DTO
     */
    public OrderResponse toOrderResponse(Order order, List<Trade> trades) {
        OrderResponse response = toOrderResponse(order);
        return new OrderResponse(
            response.getOrderId(), 
            response.getState(), 
            tradeMapper.toTradeResponseList(trades)
        );
    }
    
    /**
     * Update existing Order entity with values from OrderRequest
     * Used for order modifications
     * 
     * @param orderRequest New values from request
     * @param order Existing order to update
     */
    @Mapping(target = "id", ignore = true) // Don't change ID
    @Mapping(target = "symbol", ignore = true) // Don't change symbol
    @Mapping(target = "side", ignore = true) // Don't change side
    @Mapping(target = "ownerId", ignore = true) // Don't change owner
    @Mapping(target = "timestamp", ignore = true) // Don't change timestamp
    @Mapping(target = "state", ignore = true) // State managed by business logic
    @Mapping(target = "remainingQuantity", ignore = true) // Managed by business logic
    public abstract void updateOrderFromRequest(OrderRequest orderRequest, @MappingTarget Order order);
}
