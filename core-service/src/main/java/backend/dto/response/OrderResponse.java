package backend.dto.response;

import backend.model.OrderState;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

/**
 * DTO for order submission responses
 */
@Getter
public class OrderResponse {
    private final UUID orderId;
    private final OrderState state;
    private final List<TradeResponse> trades;
    
    public OrderResponse(UUID orderId, OrderState state, List<TradeResponse> trades) {
        this.orderId = orderId;
        this.state = state;
        this.trades = trades;
    }
}
