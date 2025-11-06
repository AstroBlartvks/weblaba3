package org.astro.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidXValidator.class)
@Documented
public @interface ValidX {
    String message() default "X должен быть одним из значений: -4, -3, -2, -1, 0, 1, 2, 3, 4";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}