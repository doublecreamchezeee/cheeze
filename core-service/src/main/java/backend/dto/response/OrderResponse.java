package backend.dto.response;

import backend.model.OrderState;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

/**
 * DTO for order submission responses
 */
@Getter
@AllArgsConstructor
public class OrderResponse {
    private final UUID orderId;
    private final OrderState state;
    private final List<TradeResponse> trades;

}
