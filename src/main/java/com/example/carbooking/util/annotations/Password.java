package com.example.carbooking.util.annotations;

import com.example.carbooking.util.validators.PasswordFormatValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

import static com.example.carbooking.util.constants.ValidationMessages.PASSWORD_FORMAT_INVALID;

@Documented
@Constraint(validatedBy = PasswordFormatValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface Password {
    String message() default PASSWORD_FORMAT_INVALID;
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

