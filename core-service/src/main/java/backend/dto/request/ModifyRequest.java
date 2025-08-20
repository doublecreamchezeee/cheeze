package backend.dto.request;

import backend.validation.AtLeastOneField;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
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
@AtLeastOneField
public class ModifyRequest {
    
    @DecimalMin(value = "0.0", inclusive = false, message = "New price must be positive")
    @Digits(integer = 10, fraction = 8, message = "New price must have at most 10 integer digits and 8 decimal places")
    private BigDecimal newPrice;
    
    @DecimalMin(value = "0.0", inclusive = false, message = "New quantity must be positive")
    @Digits(integer = 10, fraction = 8, message = "New quantity must have at most 10 integer digits and 8 decimal places")
    private BigDecimal newQuantity;
}
