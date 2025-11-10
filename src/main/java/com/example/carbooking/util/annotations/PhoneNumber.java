package com.example.carbooking.util.annotations;

import com.example.carbooking.util.validators.PhoneNumberFormatValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

import static com.example.carbooking.util.constants.ValidationMessages.PHONE_NUMBER_FORMAT_INVALID;

@Documented
@Constraint(validatedBy = PhoneNumberFormatValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface PhoneNumber {
    String message() default PHONE_NUMBER_FORMAT_INVALID;
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
