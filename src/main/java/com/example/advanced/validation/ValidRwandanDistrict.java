package com.example.advanced.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ValidRwandanDistrictValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidRwandanDistrict {
    String message() default "District must be a valid Rwandan district";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
