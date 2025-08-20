package backend.dto.request;

import backend.model.OrderSide;
import backend.model.OrderType;
import backend.validation.ValidOrder;
import jakarta.validation.constraints.*;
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
@ValidOrder
public class OrderRequest {
    
    @NotBlank(message = "Symbol is required and cannot be empty")
    @Size(min = 1, max = 20, message = "Symbol must be between 1 and 20 characters")
    private String symbol;
    
    @NotNull(message = "Order side is required")
    private OrderSide side;
    
    @NotNull(message = "Order type is required")
    private OrderType type;
    
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be positive")
    @Digits(integer = 10, fraction = 8, message = "Price must have at most 10 integer digits and 8 decimal places")
    private BigDecimal price;
    
    @NotNull(message = "Quantity is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Quantity must be positive")
    @Digits(integer = 10, fraction = 8, message = "Quantity must have at most 10 integer digits and 8 decimal places")
    private BigDecimal quantity;
    
    @NotNull(message = "Owner ID is required")
    private UUID ownerId;
}
