package backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * DTO for trade response data
 */
@Getter
@AllArgsConstructor
public class TradeResponse {
    private final UUID tradeId;
    private final String symbol;
    private final UUID buyOrderId;
    private final UUID sellOrderId;
    private final UUID buyerId;
    private final UUID sellerId;
    private final BigDecimal quantity;
    private final BigDecimal price;
    private final BigDecimal totalValue;
    private final Instant timestamp;

}
