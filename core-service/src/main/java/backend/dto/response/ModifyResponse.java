package backend.dto.response;

import lombok.Getter;

import java.util.UUID;

/**
 * DTO for order modification responses
 */
@Getter
public class ModifyResponse {
    private final UUID orderId;
    private final boolean success;
    
    public ModifyResponse(UUID orderId, boolean success) {
        this.orderId = orderId;
        this.success = success;
    }
}
