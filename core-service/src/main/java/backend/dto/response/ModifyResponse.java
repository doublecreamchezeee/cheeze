package backend.dto.response;

import backend.model.Trade;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

/**
 * DTO for order modification responses
 */
@Getter
@AllArgsConstructor
public class ModifyResponse {
    private final UUID orderId;
    private final boolean success;
    private final List<Trade> trades;
    private final String reason; // Optional reason for failure

    // Backward compatibility constructors
    public ModifyResponse(UUID orderId, boolean success) {
        this.orderId = orderId;
        this.success = success;
        this.trades = List.of();
        this.reason = null;
    }
    
    public ModifyResponse(UUID orderId, boolean success, List<Trade> trades) {
        this.orderId = orderId;
        this.success = success;
        this.trades = trades;
        this.reason = null;
    }
}
