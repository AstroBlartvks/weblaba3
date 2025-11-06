package org.astro.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidPointAreaValidator.class)
@Documented
public @interface ValidPointArea {
    String message() default "Некорректные координаты точки для проверки области";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}