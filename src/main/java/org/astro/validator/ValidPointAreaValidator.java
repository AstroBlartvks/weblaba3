package org.astro.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.astro.model.Point;

public class ValidPointAreaValidator implements ConstraintValidator<ValidPointArea, Point> {

    @Override
    public void initialize(ValidPointArea constraintAnnotation) {
    }

    @Override
    public boolean isValid(Point point, ConstraintValidatorContext context) {
        if (point == null) {
            return true;
        }

        return true;
    }

    public static boolean isPointInArea(double x, double y, double r) {

        if (x <= 0 && y >= 0) {
            return x * x + y * y <= (r * r);
        }

        if (x >= 0 && y <= 0) {
            return x <= r && y >= -r;
        }

        if (x <= 0 && y <= 0) {
            return x >= -r && y >= -x/2 + -r/2;
        }

        return false;
    }
}