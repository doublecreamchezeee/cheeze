package backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

/**
 * DTO for order modification responses
 */
@Getter
@AllArgsConstructor
public class ModifyResponse {
    private final UUID orderId;
    private final boolean success;

}
