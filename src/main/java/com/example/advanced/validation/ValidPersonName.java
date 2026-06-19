package com.example.advanced.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ValidPersonNameValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPersonName {
    String message() default "Name must contain only letters, spaces, hyphens, or apostrophes";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
