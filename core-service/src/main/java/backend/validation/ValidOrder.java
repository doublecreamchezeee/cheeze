package backend.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validation annotation to ensure LIMIT orders have a price
 */
@Documented
@Constraint(validatedBy = ValidOrderValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidOrder {
    String message() default "Price is required for LIMIT orders";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
