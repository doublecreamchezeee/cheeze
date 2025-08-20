package backend.validation;

import backend.dto.request.OrderRequest;
import backend.model.OrderType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.math.BigDecimal;

/**
 * Validator implementation for ValidOrder annotation
 */
public class ValidOrderValidator implements ConstraintValidator<ValidOrder, OrderRequest> {

    @Override
    public void initialize(ValidOrder constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(OrderRequest orderRequest, ConstraintValidatorContext context) {
        if (orderRequest == null) {
            return false;
        }
        
        // For LIMIT orders, price is required
        if (OrderType.LIMIT.equals(orderRequest.getType())) {
            if (orderRequest.getPrice() == null || orderRequest.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("Price is required and must be positive for LIMIT orders")
                       .addConstraintViolation();
                return false;
            }
        }
        
        return true;
    }
}
