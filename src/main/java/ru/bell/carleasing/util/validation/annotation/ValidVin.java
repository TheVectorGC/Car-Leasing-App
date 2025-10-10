package ru.bell.carleasing.util.validation.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import ru.bell.carleasing.util.validation.validator.VinValidator;

@Constraint(validatedBy = VinValidator.class)
@Target({ ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidVin {
    String message() default "Invalid VIN format.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
