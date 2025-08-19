package backend.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * DTO for order modification requests
 */
@Getter
@Setter
@NoArgsConstructor
public class ModifyRequest {
    private BigDecimal newPrice;
    private BigDecimal newQuantity;
}
