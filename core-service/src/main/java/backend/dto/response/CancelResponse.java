package backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

/**
 * DTO for order cancellation responses
 */
@Getter
@AllArgsConstructor
public class CancelResponse {
    private final UUID orderId;
    private final boolean success;
    private final String reason; // Optional reason for failure

    // Backward compatibility constructor
    public CancelResponse(UUID orderId, boolean success) {
        this.orderId = orderId;
        this.success = success;
        this.reason = null;
    }
}
