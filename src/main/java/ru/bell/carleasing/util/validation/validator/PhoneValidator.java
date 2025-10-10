package ru.bell.carleasing.util.validation.validator;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber.PhoneNumber;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ru.bell.carleasing.util.validation.annotation.ValidPhone;

public class PhoneValidator implements ConstraintValidator<ValidPhone, String> {
    private final PhoneNumberUtil phoneNumberUtil = PhoneNumberUtil.getInstance();

    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {
        if (s == null || s.trim().isEmpty()) {
            return true;
        }
        try {
            PhoneNumber number = phoneNumberUtil.parse(s, null);
            return phoneNumberUtil.isValidNumber(number);
        }
        catch (NumberParseException e) {
            return false;
        }
    }
}
