package com.example.advanced.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ValidEmploymentDatesValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidEmploymentDates {
    String message() default "Invalid employment dates";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
