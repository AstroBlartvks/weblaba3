package org.astro.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.astro.model.Point;

public class ValidPointAreaValidator implements ConstraintValidator<ValidPointArea, Point> {
    @Override
    public boolean isValid(Point point, ConstraintValidatorContext context) {
        if (point == null || point.getX() == null || point.getY() == null || point.getR() == null) {
            return false;
        }
        return true;
    }
}