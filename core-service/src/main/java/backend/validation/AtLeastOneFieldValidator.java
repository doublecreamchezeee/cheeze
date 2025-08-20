package backend.validation;

import backend.dto.request.ModifyRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator implementation for AtLeastOneField annotation
 */
public class AtLeastOneFieldValidator implements ConstraintValidator<AtLeastOneField, ModifyRequest> {

    @Override
    public void initialize(AtLeastOneField constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(ModifyRequest modifyRequest, ConstraintValidatorContext context) {
        if (modifyRequest == null) {
            return false;
        }
        
        // At least one field should be provided
        return modifyRequest.getNewPrice() != null || modifyRequest.getNewQuantity() != null;
    }
}
