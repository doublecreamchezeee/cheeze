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

}
