package ru.bell.carleasing.util.validation.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ru.bell.carleasing.util.validation.ValidationPatterns;
import ru.bell.carleasing.util.validation.annotation.ValidVin;

public class VinValidator implements ConstraintValidator<ValidVin, String> {
    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {
        if (s == null || s.trim().isEmpty()) {
            return true;
        }
        return ValidationPatterns.VIN_PATTERN.matcher(s).matches();
    }
}
