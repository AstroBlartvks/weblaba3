package org.astro.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PointInAreaValidator.class)
@Documented
public @interface PointInArea {
    String message() default "Точка не попадает в область";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}