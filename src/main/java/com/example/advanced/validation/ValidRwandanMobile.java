package com.example.advanced.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ValidRwandanMobileValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidRwandanMobile {
    String message() default "Mobile must be a valid Rwandan number (e.g. +250788123456 or 0788123456)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
