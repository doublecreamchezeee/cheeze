package backend.dto.response;

import lombok.Getter;

import java.util.UUID;

/**
 * DTO for order cancellation responses
 */
@Getter
public class CancelResponse {
    private final UUID orderId;
    private final boolean success;
    
    public CancelResponse(UUID orderId, boolean success) {
        this.orderId = orderId;
        this.success = success;
    }
}
