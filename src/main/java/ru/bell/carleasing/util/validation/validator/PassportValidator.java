package ru.bell.carleasing.util.validation.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ru.bell.carleasing.util.validation.ValidationPatterns;
import ru.bell.carleasing.util.validation.annotation.ValidPassport;

public class PassportValidator implements ConstraintValidator<ValidPassport, String> {
    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {
        if (s == null || s.trim().isEmpty()) {
            return true;
        }
        return ValidationPatterns.PASSPORT_PATTERN.matcher(s).matches();
    }
}
