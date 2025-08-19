package backend.dto.request;

import backend.model.OrderSide;
import backend.model.OrderType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO for order submission requests
 */
@Getter
@Setter
@NoArgsConstructor
public class OrderRequest {
    private String symbol;
    private OrderSide side;
    private OrderType type;
    private BigDecimal price;
    private BigDecimal quantity;
    private UUID ownerId;
}
